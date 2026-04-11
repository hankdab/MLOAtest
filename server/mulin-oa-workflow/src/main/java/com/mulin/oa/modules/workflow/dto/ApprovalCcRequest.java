package com.mulin.oa.modules.workflow.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class ApprovalCcRequest {

    private String comment;

    @NotEmpty
    private List<Long> targetUserIds;
}
