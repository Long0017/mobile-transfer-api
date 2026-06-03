package com.jdb.mbapi.transtermbapi.model.v2.feeAndRate;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FeeRateRes {
    private DailyQuota dailyQuota;
    private PerTransferLimit perTransferLimit;
    private List<ExchangeRates> exchangeRates;
    private List<FixedFees> fixedFees;
    private List<PercentageFees> percentageFees = new ArrayList<>();
    private FeeMin feeMin;
    private FeeMax feeMax;
    private Attachment attachment;
}
