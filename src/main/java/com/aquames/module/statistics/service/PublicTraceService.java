package com.aquames.module.statistics.service;

import com.aquames.module.statistics.vo.PublicTraceVO;

/**
 * 公开成品追溯服务：基于工单号汇总并脱敏为可公开的追溯报告。
 */
public interface PublicTraceService {

    PublicTraceVO loadPublicTrace(String woNo);
}
