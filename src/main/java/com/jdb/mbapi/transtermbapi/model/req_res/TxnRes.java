package com.jdb.mbapi.transtermbapi.model.req_res;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TxnRes {
    private String refNo;
    private String exReferenceNo;
    private String sourceCustNo;
    private String sourceAccountNo;
    private String sourceAccountName;
    private String sourceCurrency;
    private String destBankCode;
    private String destCustNo;
    private String destAccountNo;
    private String destAccountName;
    private String destCurrency;
    private BigDecimal txnAmount;
    private BigDecimal txnLcyAmount;
    private BigDecimal feeAmount;
    private BigDecimal feeLcyAmount;
    private String memo;
    private String imgUrl;
    private String txnDateTime;
}
