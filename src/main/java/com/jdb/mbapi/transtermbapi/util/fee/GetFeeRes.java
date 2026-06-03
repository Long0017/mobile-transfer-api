package com.jdb.mbapi.transtermbapi.util.fee;

import com.jdb.mbapi.transtermbapi.model.accInfo.ExchangeRate;
import com.jdb.mbapi.transtermbapi.model.accInfo.FeeListInfo;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GetFeeRes {
    private Boolean status;
    private String message;
    private String custNo;
    private BigDecimal txnLimitPerDay;
    private List<ExchangeRate> exchangeRate;
    private List<FeeListInfo> feeList;
}
