package com.mulin.oa.modules.system.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CustomerDto {

    private Long id;
    private String customerCode;
    private String customerName;
    private String customerType;
    private String industryType;
    private String status;
}
