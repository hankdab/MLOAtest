package com.mulin.oa.modules.workflow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalAddsignRequest {

    private String comment;

    @NotNull
    private Long targetUserId;
}
