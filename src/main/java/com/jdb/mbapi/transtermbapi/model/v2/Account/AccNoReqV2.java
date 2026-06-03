package com.jdb.mbapi.transtermbapi.model.v2.Account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccNoReqV2 {
    @NotBlank(message = "requestId is required")
    private String requestId;

    @NotBlank(message = "type is required")
    private String type;

    @NotBlank(message = "external Reference is required")
    private String externalReference;

    @Valid
    private SourceReq source;

    @Valid
    private DestinationAccReq destination;

    @NotBlank(message = "language is required")
    private String language;
}
