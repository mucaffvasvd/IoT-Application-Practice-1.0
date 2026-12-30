package com.aquames.module.collection.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 手动/定时 Modbus 轮询结果。
 */
@Data
public class CollectPollResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pollTime;
    private int totalSlaves;
    private int successCount;
    private int failCount;
    private List<PollDetail> details = new ArrayList<>();

    @Data
    public static class PollDetail implements Serializable {
        private static final long serialVersionUID = 1L;
        private String type;
        private String typeLabel;
        private Integer slaveId;
        private Long stationId;
        private Long equipmentId;
        private boolean success;
        private String rawValue;
        private String parsedValue;
        private String parsedUnit;
        private Long recordId;
        private String message;
    }
}
