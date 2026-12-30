package com.aquames.common;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果（设计规格 2.3.3），由 PageHelper 分页结果转换而来。
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private long total;
    private int pageNum;
    private int pageSize;
    private List<T> list;

    public static <T> PageResult<T> of(long total, int pageNum, int pageSize, List<T> list) {
        PageResult<T> page = new PageResult<>();
        page.setTotal(total);
        page.setPageNum(pageNum);
        page.setPageSize(pageSize);
        page.setList(list == null ? Collections.<T>emptyList() : list);
        return page;
    }

    public static <T> PageResult<T> empty(int pageNum, int pageSize) {
        return of(0L, pageNum, pageSize, Collections.<T>emptyList());
    }
}