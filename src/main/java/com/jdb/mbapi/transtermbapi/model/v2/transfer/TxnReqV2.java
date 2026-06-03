package com.jdb.mbapi.transtermbapi.model.v2.transfer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TxnReqV2 {
    @NotBlank(message = "request Id is required")
    private String requestId;
    @NotBlank(message = "type is required")
    private String type;
    @NotBlank(message = "External Reference is required")
    private String externalReference;
    @Valid
    private Source source;
    @Valid
    private Destination destination;
    @Valid
    private Amount amount;
    @Valid
    private Fee fee;
    @NotBlank(message = "Purpose is required")
    private String purpose;
    private String imgUrl;
    @NotBlank(message = "request Id is required")
    private String language;
}
