package com.mulin.oa.modules.request.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class InternalPurchaseRequestCreateRequest {

    @NotNull
    private Long templateId;

    @NotNull
    private LocalDate requestDate;

    @NotNull
    private Long projectId;

    @NotBlank
    private String purchasePurpose;

    @NotBlank
    private String contactName;

    @NotBlank
    private String contactMobile;

    @NotNull
    private BigDecimal laborHandlingFee;

    @NotNull
    private BigDecimal otherExtraFee;

    @Valid
    @NotEmpty
    private List<PurchaseItemCreateRequest> items;
}
