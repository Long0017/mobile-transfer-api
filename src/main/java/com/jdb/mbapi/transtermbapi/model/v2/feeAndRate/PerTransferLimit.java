package com.jdb.mbapi.transtermbapi.model.v2.feeAndRate;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerTransferLimit {
    private String currency;
    private String amount;
}
