package com.jdb.mbapi.transtermbapi.model.accInfo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExchangeRate {
    private String sourceCurrency;
    private String destCurrency;
    private BigDecimal rate;
   // private String localCurency;
   // private BigDecimal localRate;
}
