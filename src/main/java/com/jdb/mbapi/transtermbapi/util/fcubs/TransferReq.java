package com.jdb.mbapi.transtermbapi.util.fcubs;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferReq {
    private String requestId;
    private String functionCode;
    private String prd;
    private String txnAcc;
    private String txnCcy;
    private BigDecimal txnAmt;
    private String offsetCustNo;
    private String offsetAcc;
    private String offsetCcy;
    private String narrative;
    private String chgComp;
    private BigDecimal chtAmt;
    private String companyId;
    private String billCode;
    private String billNo;
    private String billName;
    private String billDesc;
    private String provinceId;
    private String memo;
    private String imgUrl;
    private String remark;
}
