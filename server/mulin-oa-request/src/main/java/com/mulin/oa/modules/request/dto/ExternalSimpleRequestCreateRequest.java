package com.mulin.oa.modules.request.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class ExternalSimpleRequestCreateRequest {

    @NotNull
    private LocalDate requestDate;

    @NotBlank
    private String requestType;

    @NotBlank
    private String demandDesc;
}
