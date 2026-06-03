package com.jdb.mbapi.transtermbapi.model.req_res;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TxnHisRes {
    private String functionCode;
    private String txnDateTime;
    private String refNo;
    private String exReferenceNo;
    private String sourceCustNo;
    private String sourceAccountNo;
    private String sourceAccountName;
    private String sourceCurrency;
    private String destCustNo;
    private String billCode;
    private String billId; // tax id payment
    private String billNo;
    private String billName;
    private String billCurrency;
    private String provinceId;
    private BigDecimal txnAmount;
    private BigDecimal txnLcyAmount;
    private BigDecimal feeAmount;
    private BigDecimal feeLcyAmount;
    private String memo;
    private String imgUrl;

}
