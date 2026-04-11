package com.mulin.oa.modules.request.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class PurchaseItemCreateRequest {

    @NotBlank
    private String itemName;

    private String itemSpec;

    private String itemUnit;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal itemQty;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal itemPrice;

    private String remark;
}
