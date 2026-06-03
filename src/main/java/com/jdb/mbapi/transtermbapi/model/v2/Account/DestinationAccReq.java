package com.jdb.mbapi.transtermbapi.model.v2.Account;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DestinationAccReq {
    @NotBlank(message = "number is required")
    private String number;

    @NotBlank(message = "bankCode is required")
    private String bankCode;
}
