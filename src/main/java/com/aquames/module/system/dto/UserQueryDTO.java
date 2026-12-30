package com.aquames.module.system.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String userName;
    private String nickName;
    private String phone;
    private Integer status;
}
