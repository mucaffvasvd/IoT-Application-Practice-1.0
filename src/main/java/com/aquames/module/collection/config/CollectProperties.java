package com.aquames.module.collection.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据采集配置，绑定 application-collect.yml 中 aquames.collect.*。
 */
@Data
@Component
@ConfigurationProperties(prefix = "aquames.collect")
public class CollectProperties {

    /** 是否启用定时轮询采集（false 时只保留手工补录 / CSV 回放） */
    private boolean enabled = false;
    /** 轮询周期（毫秒），建议 1000~5000 */
    private long pollIntervalMs = 2000L;
    private Serial serial = new Serial();
    private List<Slave> slaves = new ArrayList<>();

    @Data
    public static class Serial {
        private String port = "COM1";
        private int baudRate = 9600;
        private int dataBits = 8;
        private int stopBits = 1;
        private String parity = "none";
    }

    @Data
    public static class Slave {
        /** card / weight / count */
        private String type;
        /** 从站地址 1~247 */
        private Integer slaveId;
        /** 保持寄存器起始地址 */
        private Integer registerAddr;
        /** 读取寄存器数量（重量/盘数须为 1，卡号支持 1~10） */
        private Integer registerCount;
        /** 关联工位 ID（org_type=6） */
        private Long stationId;
        /** 关联采集设备 ID（可空） */
        private Long equipmentId;
    }
}
