package com.mulin.oa.modules.system.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProjectDto {

    private Long id;
    private String projectCode;
    private String projectName;
    private Long businessLineId;
    private String businessLineName;
    private String managerName;
    private BigDecimal budgetAmount;
    private BigDecimal usedBudgetAmount;
    private String status;
}
