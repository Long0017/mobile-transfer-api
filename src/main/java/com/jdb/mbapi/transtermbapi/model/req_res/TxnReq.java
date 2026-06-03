package com.jdb.mbapi.transtermbapi.model.req_res;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


import java.math.BigDecimal;


@Data
public class TxnReq {
    @NotBlank(message = "request Id is required")
    private String requestId;

    @NotBlank(message = "Type is required")
    private String txnType; // TFR or P2P

    @NotBlank(message = "Source Customer No is required")
    private String sourceCustNo;

    @NotBlank(message = "Source Account No is required")
    private String sourceAccountNo;

    @NotBlank(message = "Source Account Name is required")
    private String sourceAccountName;

    @NotBlank(message = "Source Currency is required")
    private String sourceCurrency;

    @NotBlank(message = "ExReference No is required")
    private String exReferenceNo;

    @NotBlank(message = "Dest Bank Code is required")
    private String destBankCode;

    private String destCustNo;

    @NotBlank(message = "Dest Account No is required")
    private String destAccountNo;

    @NotBlank(message = "Dest Account Name is required")
    private String destAccountName;

    @NotBlank(message = "Dest Currency is required")
    private String destCurrency;

    @NotNull(message = "Transfer Amount is required")
    private BigDecimal txnAmount;

    @NotNull(message = "Fee Amount is required")
    private BigDecimal feeAmount;

    @NotBlank(message = "Memo is required")
    private String memo;

    private String imgUrl;
}
