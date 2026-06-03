package com.jdb.mbapi.transtermbapi.model.accInfo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SourceAccountInfo {
    private String exReferenceNo;
    private String sourceCustNo;
    private BigDecimal txnLimitPerDay;
    private List<ExchangeRate> exchangeRate;
    private List<FeeListInfo> feeList;

}
