package com.jdb.mbapi.transtermbapi.model.accInfo.V1;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

import com.jdb.mbapi.transtermbapi.model.accInfo.ExchangeRate;

@Data
public class SourceAccountInfoV1 {
    private String exReferenceNo;
    private String sourceCustNo;
    private String sourceBankName;
    private BigDecimal txnLimitPerDay;
    private List<ExchangeRateV1> exchangeRate;
    private List<FeeListInfoV1> feeList;

}
