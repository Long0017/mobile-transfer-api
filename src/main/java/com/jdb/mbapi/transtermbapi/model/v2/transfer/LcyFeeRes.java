package com.jdb.mbapi.transtermbapi.model.v2.transfer;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LcyFeeRes {
    private String amount;
    private String currency;
}
