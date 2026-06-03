package com.jdb.mbapi.transtermbapi.util.fee.V1;

import com.jdb.mbapi.transtermbapi.model.accInfo.V1.ExchangeRateV1;
import com.jdb.mbapi.transtermbapi.model.accInfo.V1.FeeListInfoV1;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GetFeeResV1 {
    private Boolean status;
    private String message;
    private String custNo;
    private BigDecimal txnLimitPerDay;
    private List<ExchangeRateV1> exchangeRate;
    private List<FeeListInfoV1> feeList;
}
