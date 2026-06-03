package com.jdb.mbapi.transtermbapi.model.v2.feeAndRate;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FixedFees {
    private String currency;
    private String atLeast;
    private String amount;
}
