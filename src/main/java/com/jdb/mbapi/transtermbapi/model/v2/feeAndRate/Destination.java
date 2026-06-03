package com.jdb.mbapi.transtermbapi.model.v2.feeAndRate;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class Destination {
    private String cif;
    @NotBlank(message = "dest number is required")
    private String number;
    @NotBlank(message = "dest displayName is required")
    private String displayName;
    @NotBlank(message = "dest currency is required")
    private String currency;
    @NotBlank(message = "dest bankName is required")
    private String bankName;
    @NotBlank(message = "dest bankCode is required")
    private String bankCode;
}
