package com.aquames.module.collection.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 采集配置与运行状态视图（读取 application-collect.yml 与内存运行状态）。
 */
@Data
public class CollectionConfigVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 是否启用定时 Modbus 轮询 */
    private boolean enabled;
    /** 轮询周期（毫秒） */
    private long pollIntervalMs;
    private SerialConfig serial;
    private List<SlaveConfig> slaves = new ArrayList<>();
    private RuntimeStatus runtime;
    private CollectStatsVO stats;

    @Data
    public static class SerialConfig implements Serializable {
        private static final long serialVersionUID = 1L;
        private String port;
        private Integer baudRate;
        private Integer dataBits;
        private Integer stopBits;
        private String parity;
    }

    @Data
    public static class SlaveConfig implements Serializable {
        private static final long serialVersionUID = 1L;
        private String type;
        private String typeLabel;
        private Integer slaveId;
        private Integer registerAddr;
        private Integer registerCount;
        private Long stationId;
        private String stationCode;
        private String stationName;
        private Long equipmentId;
        private String equipmentCode;
        private String equipmentName;
        private String parseRule;
    }

    @Data
    public static class RuntimeStatus implements Serializable {
        private static final long serialVersionUID = 1L;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime lastPollTime;
        private Boolean lastSuccess;
        private String lastMessage;
        private Integer lastSuccessCount;
        private Integer lastFailCount;
        private Long pollCount;
    }
}
