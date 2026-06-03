package com.jdb.mbapi.transtermbapi.model.v2.feeAndRate;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Source {
    @NotBlank(message = "Source Customer No is required")
    private String cif;

    @NotBlank(message = "Source Number is required")
    private String number;

    @NotBlank(message = "Source Display Name is required")
    private String displayName;

    @NotBlank(message = "Source Currency is required")
    private String currency;

    @NotBlank(message = "Source Bank Name is required")
    private String bankName;

    @NotBlank(message = "Source Bank Code is required")
    private String bankCode;
}
