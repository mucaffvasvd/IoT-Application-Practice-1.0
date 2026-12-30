package com.aquames.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页查询参数基类：pageNum 从 1 开始，pageSize 默认 10、最大 100。
 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageNum = 1;
    private Integer pageSize = 10;

    public int safePageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public int safePageSize() {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
