package com.jdb.mbapi.transtermbapi.model.accInfo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FeeStructure {
    private BigDecimal from;
    private BigDecimal feeAmount;
}
