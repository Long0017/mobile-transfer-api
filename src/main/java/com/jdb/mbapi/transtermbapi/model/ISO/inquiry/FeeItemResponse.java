package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeeItemResponse {
    private BigDecimal from;

    private BigDecimal feeamount=BigDecimal.ZERO;

    private BigDecimal feepercent=BigDecimal.ZERO;
}
