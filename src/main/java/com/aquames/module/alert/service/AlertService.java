package com.aquames.module.alert.service;

import com.aquames.framework.security.LoginUser;
import com.aquames.module.alert.vo.AlertListVO;

/**
 * 规则预警服务：实时计算预警，结合当前用户权限与个人已读/忽略状态返回。
 */
public interface AlertService {

    /**
     * 查询当前用户可见的预警（含已忽略项，附汇总统计）。
     *
     * @param user   当前登录用户
     * @param status 可选状态过滤：NEW / ACK / IGNORED；为空返回全部
     */
    AlertListVO query(LoginUser user, String status);

    void ack(LoginUser user, String key);

    void ignore(LoginUser user, String key);

    void restore(LoginUser user, String key);
}
