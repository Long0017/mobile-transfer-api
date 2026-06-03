package com.jdb.mbapi.transtermbapi.model.v2.feeAndRate;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExchangeRates {
    private String fromCurrency;
    private String toCurrency;
    private String rate;
}
