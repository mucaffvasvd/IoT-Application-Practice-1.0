package com.aquames.common;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体公共审计字段（create_by / create_time / update_by / update_time）。
 */
@Data
public class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;
}