package com.jdb.mbapi.transtermbapi.model.accInfo.V1;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExchangeRateV1 {
    private String sourceCurrency;
    private String destCurrency;
    private BigDecimal rate;
   // private String localCurency;
   // private BigDecimal localRate;
}
