package com.jdb.mbapi.transtermbapi.model.v2.TopupTD;


import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TdtopupPayin {
    @JacksonXmlProperty(localName  = "FUND_OPT")
    private String fundOpt;
    @JacksonXmlProperty(localName  = "AMNT")
    private String amount;
    @JacksonXmlProperty(localName  = "OFFSET_BRN")
    private String offsetBranch;
    @JacksonXmlProperty(localName  = "OFFSET_ACCOUNT")
    private String offsetAccount;
    @JacksonXmlProperty(localName  = "PECENT")
    private String percent;
    @JacksonXmlProperty(localName  = "OFFSET_AMOUNT")
    private String offsetAmount;
    @JacksonXmlProperty(localName  = "OFFSET_CCY")
    private String offsetCurrency;
}
