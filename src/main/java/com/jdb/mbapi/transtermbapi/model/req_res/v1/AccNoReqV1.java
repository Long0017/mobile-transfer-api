package com.jdb.mbapi.transtermbapi.model.req_res.v1;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;



@Data
public class AccNoReqV1 {
    @NotBlank(message = "request Id is required")
    private String requestId;

    @NotBlank(message = "txnType is required")
    private String txnType; // TFR or P2P

    @NotBlank(message = "Source Customer No is required")
    private String sourceCustNo;

    @NotBlank(message = "Source Account No is required")
    private String sourceAccountNo;

    @NotBlank(message = "Source CCY is required")
    private String sourceCurrency;

    @NotBlank(message = "Destination Bank Code No is required")
    private String destBankCode;

    @NotBlank(message = "Destination Account No is required")
    private String destAccountNo;

    @NotBlank(message = "ExReferenceNo is required")
    private String exReferenceNo;
    @NotBlank(message = "language is required")
	private String language;

}
