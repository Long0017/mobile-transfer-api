package com.jdb.mbapi.transtermbapi.model.accInfo.V1;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FeeStructureV1 {
    private BigDecimal from;
    private BigDecimal feeAmount;
}
