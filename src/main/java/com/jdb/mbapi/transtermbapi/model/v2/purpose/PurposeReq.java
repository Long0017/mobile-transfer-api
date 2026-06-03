package com.jdb.mbapi.transtermbapi.model.v2.purpose;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PurposeReq {
    @NotBlank(message = "request Id is required")
    private String requestId;
    @NotBlank(message = "language is required")
    private String language;
}
