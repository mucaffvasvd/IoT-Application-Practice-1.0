package com.aquames.module.collection.adapter;

import com.aquames.common.BusinessException;
import com.aquames.module.collection.config.CollectProperties;
import com.fazecast.jSerialComm.SerialPort;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Locale;

/**
 * Modbus RTU 主站适配器：通过 jSerialComm 打开串口，使用功能码 03（读保持寄存器）读取从站寄存器。
 * <p>
 * 协议细节封装在本类中，上层 CollectionService 只接收原始值字符串。
 * 未启用定时轮询（aquames.collect.enabled=false）时不会主动访问串口；
 * 手工点击“立即轮询”或定时任务触发时才打开串口。
 */
@Component
public class ModbusMasterAdapter {

    private static final int FUNCTION_READ_HOLDING = 0x03;
    private static final int READ_TIMEOUT_MS = 800;
    private static final int WRITE_TIMEOUT_MS = 800;

    private final CollectProperties properties;

    public ModbusMasterAdapter(CollectProperties properties) {
        this.properties = properties;
    }

    /**
     * 读取一个从站的保持寄存器，返回寄存器原始值十六进制串（如 0x092E；多个寄存器依次拼接为 0x + 4位十六进制×N）。
     */
    public String readHoldingRegistersAsRaw(CollectProperties.Slave slave) {
        if (slave == null) {
            throw new BusinessException("从站配置为空");
        }
        Integer slaveId = slave.getSlaveId();
        Integer registerAddr = slave.getRegisterAddr();
        Integer registerCount = slave.getRegisterCount() == null ? 1 : slave.getRegisterCount();
        if (slaveId == null || slaveId < 1 || slaveId > 247) {
            throw new BusinessException("从站地址必须在 1~247 之间");
        }
        if (registerAddr == null || registerAddr < 0 || registerAddr > 65535) {
            throw new BusinessException("寄存器地址必须在 0~65535 之间");
        }
        if (registerCount < 1 || registerCount > 125) {
            throw new BusinessException("寄存器数量必须在 1~125 之间");
        }

        CollectProperties.Serial serial = properties.getSerial();
        String portName = serial.getPort() == null ? "" : serial.getPort().trim();
        if (portName.isEmpty()) {
            throw new BusinessException("串口号未配置");
        }

        byte[] request = buildReadRequest(slaveId, registerAddr, registerCount);
        SerialPort port = SerialPort.getCommPort(portName);
        try {
            port.setComPortParameters(serial.getBaudRate(), serial.getDataBits(), serial.getStopBits(), parityValue(serial.getParity()));
            port.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, READ_TIMEOUT_MS, WRITE_TIMEOUT_MS);
            if (!port.openPort()) {
                throw new BusinessException("串口 " + portName + " 打开失败，请确认虚拟串口/Modbus 从站已启动");
            }
            port.writeBytes(request, request.length);
            int expected = 5 + registerCount * 2;
            byte[] response = new byte[expected];
            int read = port.readBytes(response, expected);
            if (read < 0) {
                throw new BusinessException("从站 " + slaveId + " 响应超时（未读取到完整 Modbus 报文）");
            }
            if (read < expected) {
                if (read >= 5 && ((response[1] & 0xFF) & 0x80) != 0) {
                    int exceptionCode = response[2] & 0xFF;
                    throw new BusinessException("Modbus 异常响应：功能码 " + String.format("0x%02X", response[1] & 0xFF)
                            + "，异常码 " + String.format("0x%02X", exceptionCode));
                }
                throw new BusinessException("从站 " + slaveId + " 响应超时或长度不足（期望 " + expected + " 字节，实际 " + read + " 字节）");
            }
            validateResponse(response, slaveId, registerCount);
            return extractRawHex(response, registerCount);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("读取串口 " + portName + " / 从站 " + slaveId + " 失败：" + safeMessage(e));
        } finally {
            try {
                if (port.isOpen()) {
                    port.closePort();
                }
            } catch (Exception ignored) {
                // 关闭失败不影响业务结果
            }
        }
    }

    private byte[] buildReadRequest(int slaveId, int registerAddr, int registerCount) {
        byte[] frame = new byte[8];
        frame[0] = (byte) (slaveId & 0xFF);
        frame[1] = (byte) FUNCTION_READ_HOLDING;
        frame[2] = (byte) ((registerAddr >> 8) & 0xFF);
        frame[3] = (byte) (registerAddr & 0xFF);
        frame[4] = (byte) ((registerCount >> 8) & 0xFF);
        frame[5] = (byte) (registerCount & 0xFF);
        int crc = crc16(frame, 6);
        frame[6] = (byte) (crc & 0xFF);
        frame[7] = (byte) ((crc >> 8) & 0xFF);
        return frame;
    }

    private void validateResponse(byte[] response, int slaveId, int registerCount) {
        if ((response[0] & 0xFF) != slaveId) {
            throw new BusinessException("Modbus 响应从站地址不匹配（期望 " + slaveId + "，实际 " + (response[0] & 0xFF) + "）");
        }
        int function = response[1] & 0xFF;
        if ((function & 0x80) != 0) {
            throw new BusinessException("Modbus 异常响应：功能码 " + String.format("0x%02X", function)
                    + "，异常码 " + String.format("0x%02X", response[2] & 0xFF));
        }
        if (function != FUNCTION_READ_HOLDING) {
            throw new BusinessException("Modbus 响应功能码不正确（期望 0x03，实际 " + String.format("0x%02X", function) + "）");
        }
        int byteCount = response[2] & 0xFF;
        if (byteCount != registerCount * 2) {
            throw new BusinessException("Modbus 响应字节数不正确（期望 " + (registerCount * 2) + "，实际 " + byteCount + "）");
        }
        int expectedCrc = crc16(response, response.length - 2);
        int actualCrc = (response[response.length - 2] & 0xFF) | ((response[response.length - 1] & 0xFF) << 8);
        if (expectedCrc != actualCrc) {
            throw new BusinessException("Modbus 响应 CRC 校验失败");
        }
    }

    private String extractRawHex(byte[] response, int registerCount) {
        StringBuilder sb = new StringBuilder("0x");
        for (int i = 0; i < registerCount; i++) {
            int hi = response[3 + i * 2] & 0xFF;
            int lo = response[4 + i * 2] & 0xFF;
            int value = (hi << 8) | lo;
            sb.append(String.format("%04X", value));
        }
        return sb.toString();
    }

    private int parityValue(String parity) {
        String p = parity == null ? "none" : parity.trim().toLowerCase(Locale.ROOT);
        if ("odd".equals(p)) {
            return SerialPort.ODD_PARITY;
        }
        if ("even".equals(p)) {
            return SerialPort.EVEN_PARITY;
        }
        if ("mark".equals(p)) {
            return SerialPort.MARK_PARITY;
        }
        if ("space".equals(p)) {
            return SerialPort.SPACE_PARITY;
        }
        return SerialPort.NO_PARITY;
    }

    /** Modbus RTU CRC16（多项式 0xA001，初值 0xFFFF，小端序写入报文）。 */
    public static int crc16(byte[] data, int length) {
        int crc = 0xFFFF;
        for (int i = 0; i < length; i++) {
            crc ^= (data[i] & 0xFF);
            for (int bit = 0; bit < 8; bit++) {
                if ((crc & 0x0001) != 0) {
                    crc = (crc >> 1) ^ 0xA001;
                } else {
                    crc >>= 1;
                }
            }
        }
        return crc & 0xFFFF;
    }

    private String safeMessage(Exception e) {
        if (e instanceof IOException) {
            String m = e.getMessage();
            return m == null || m.trim().isEmpty() ? "串口读写异常" : m;
        }
        String m = e.getMessage();
        return m == null || m.trim().isEmpty() ? e.getClass().getSimpleName() : m;
    }
}
