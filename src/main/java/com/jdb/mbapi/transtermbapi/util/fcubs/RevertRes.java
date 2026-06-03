package com.jdb.mbapi.transtermbapi.util.fcubs;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RevertRes {
    private Boolean status;
    private String message;
    private String extRefNo;
    private String trnRefNo;
    private String productCode;
    private String brn;
    private String txnBrn;
    private String txnCustNo;
    private String txnAccName;
    private String txnAcc;
    private String txnCcy;
    private BigDecimal txnAmt;
    private String txnTrn;
    private String offsetBrn;
    private String offsetCustNo;
    private String offsetAccName;
    private String offsetAcc;
    private String offsetCcy;
    private BigDecimal offsetAmt;
    private String offsetTrn;
    private BigDecimal xRate;
    private BigDecimal lcyAmt;
    private BigDecimal tcyChgAmt;
    private BigDecimal tcyTotChgAmt;
    private String narrative;
    private String trackReverse;
    private BigDecimal lcyXrate;
    private String makerId;
    private String makerStamp;
    private String checkerId;
    private String checkerStamp;
    private String recStat;
    private String authStat;
    private BigDecimal lcyChgAmt;
    private String drAcc;
    private String txnDrCr;
    private String ft;
    private BigDecimal lcyTotChgAmt;
    private BigDecimal chgAmt;
    private String chgCcy;
    private String chgComp;
    private String chgGl;

}
