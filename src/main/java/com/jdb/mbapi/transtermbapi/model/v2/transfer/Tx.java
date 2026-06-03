package com.jdb.mbapi.transtermbapi.model.v2.transfer;

import lombok.Data;

@Data
public class Tx {
    private String referenceNumber;
    private String externalReference;
    private String type;
    private SourceRes source;
    private DestinationRes destination;
    private AmountRes amount;
    private FeeRes fee;
    private LcyAmountRes lcyAmount;
    private LcyFeeRes lcyFee;
    private String purpose;
    private String time;
}
