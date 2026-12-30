package com.aquames.module.production.service;

import com.aquames.common.PageResult;
import com.aquames.module.production.dto.AttendanceCheckInDTO;
import com.aquames.module.production.dto.AttendanceQueryDTO;
import com.aquames.module.production.vo.AttendanceVO;

/**
 * 上岗记录服务：上岗登记与下岗登记。
 */
public interface AttendanceService {

    PageResult<AttendanceVO> page(AttendanceQueryDTO query);

    AttendanceVO getById(Long attId);

    void checkIn(AttendanceCheckInDTO dto);

    void checkOut(Long attId);
}
