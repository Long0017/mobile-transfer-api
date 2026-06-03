package com.jdb.mbapi.transtermbapi.model.v2.Account;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SourceReq {
    @NotBlank(message = "Customer No is required")
    private String cif;

    @NotBlank(message = "Number is required")
    private String number;

    @NotBlank(message = "Currency is required")
    private String currency;
}
