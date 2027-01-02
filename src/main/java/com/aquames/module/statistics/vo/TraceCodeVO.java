package com.aquames.module.statistics.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 成品溯源码生成结果（内部追溯页使用，含公开链接与二维码地址）。
 */
@Data
public class TraceCodeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String woNo;
    private String productName;
    private String token;
    private String traceUrl;
    private String qrUrl;
    private String qrDownloadUrl;
}
