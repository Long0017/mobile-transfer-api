package com.jdb.mbapi.transtermbapi.model.v2.feeAndRate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FeesRateReq {
    @NotBlank(message = "requestId is required")
    private String requestId;

    @NotBlank(message = "type is required")
    private String type;

    @NotBlank(message = "external Reference is required")
    private String externalReference;

    @Valid
    private Source source;

    @Valid
    private Destination destination;

    @NotBlank(message = "language is required")
    private String language;
}
