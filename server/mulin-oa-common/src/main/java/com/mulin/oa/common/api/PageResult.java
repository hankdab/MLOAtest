package com.mulin.oa.common.api;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PageResult<T> {

    private List<T> list;
    private long total;
    private long pageNo;
    private long pageSize;
}
