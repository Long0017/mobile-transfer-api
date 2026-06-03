package com.jdb.mbapi.transtermbapi.util.fee.V1;

import com.jdb.mbapi.transtermbapi.model.accInfo.ExchangeRate;
import com.jdb.mbapi.transtermbapi.model.accInfo.FeeListInfo;
import com.jdb.mbapi.transtermbapi.model.accInfo.V1.ExchangeRateV1;
import com.jdb.mbapi.transtermbapi.model.accInfo.V1.FeeListInfoV1;
import com.jdb.mbapi.transtermbapi.model.v2.feeAndRate.Attachment;
import com.jdb.mbapi.transtermbapi.model.v2.feeAndRate.FeeMax;
import com.jdb.mbapi.transtermbapi.model.v2.feeAndRate.FeeMin;
import com.jdb.mbapi.transtermbapi.model.v2.feeAndRate.PercentageFees;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GetFeeResNewV1 {
    private Boolean status;
    private String message;
    private String custNo;
    private BigDecimal txnLimitPerDay;
    private BigDecimal txnLimitPerTxn;
    private List<ExchangeRate> exchangeRate;
    private List<FeeListInfo> feeList;
    private List<PercentageFees> percentageFees;
    private FeeMin feeMin;
    private FeeMax feeMax;
    private Attachment attachment;
}
