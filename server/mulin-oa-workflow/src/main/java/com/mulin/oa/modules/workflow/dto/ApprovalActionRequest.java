package com.mulin.oa.modules.workflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApprovalActionRequest {

    @NotBlank
    private String comment;

    private Long signatureFileId;
}
