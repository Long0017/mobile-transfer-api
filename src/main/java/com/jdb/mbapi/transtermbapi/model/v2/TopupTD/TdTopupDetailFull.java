package com.jdb.mbapi.transtermbapi.model.v2.TopupTD;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TdTopupDetailFull {
    @JacksonXmlProperty(localName = "ACCOUNT_BRANCH")
    private String accountBranch;
    @JacksonXmlProperty(localName = "AC_NO")
    private String acNo;
    @JacksonXmlProperty(localName = "CCY")
    private String ccy;
    @JacksonXmlProperty(localName = "TOPUP_REF_NO")
    private String topupRefNo;
    @JacksonXmlProperty(localName = "TOPUP_AMT")
    private String topupAmt;
    @JacksonXmlProperty(localName = "NARRATIVE")
    private String narrative;
    @JacksonXmlProperty(localName = "VALUEDATE")
    private String valueDate;
    @JacksonXmlProperty(localName = "MATURITY_AMT")
    private String maturityAmt;
    @JacksonXmlProperty(localName = "ACC_DESC")
    private String accDesc;
    @JacksonXmlProperty(localName = "EXT_REFERENCE")
    private String extReference;
    @JacksonXmlProperty(localName = "TOPUP_DATE")
    private String topupDate;
    @JacksonXmlProperty(localName = "TD_OPEN_DATE")
    private String tdOpenDate;
    @JacksonXmlProperty(localName = "DAYS")
    private String days;
    @JacksonXmlProperty(localName = "MONTHS")
    private String months;
    @JacksonXmlProperty(localName = "YEARS")
    private String years;
    @JacksonXmlProperty(localName = "MATDT")
    private String matDt;
    @JacksonXmlProperty(localName = "TDAMT_BEFORE_TOPUP")
    private String tdAmtBeforeTopup;
    @JacksonXmlProperty(localName = "TDAMT_AFTER_TOPUP")
    private String tdAmtAfterTopup;
    @JacksonXmlProperty(localName = "MATAMT_AFTER_TOPUP")
    private String matAmtAfterTopup;
    @JacksonXmlProperty(localName = "INT_RATE_OPTION")
    private String intRateOption;
    @JacksonXmlProperty(localName = "CUSTOMER_NAME")
    private String customerName;
    @JacksonXmlProperty(localName = "CUST_NO")
    private String custNo;
    @JacksonXmlProperty(localName = "REMITTER_NAME")
    private String remitterName;
    @JacksonXmlProperty(localName = "MAKER")
    private String maker;
    @JacksonXmlProperty(localName = "MAKERSTAMP")
    private String makerStamp;
    @JacksonXmlProperty(localName = "CHECKER")
    private String checker;
    @JacksonXmlProperty(localName = "CHECKERSTAMP")
    private String checkerStamp;
    @JacksonXmlProperty(localName = "MODNO")
    private String modNo;
    @JacksonXmlProperty(localName = "TXNSTAT")
    private String txnStat;
    @JacksonXmlProperty(localName = "AUTHSTAT")
    private String authStat;
    @JacksonXmlProperty(localName = "Tdtopup-Payin")
    private TdtopupPayin tdtopupPayin;
}
