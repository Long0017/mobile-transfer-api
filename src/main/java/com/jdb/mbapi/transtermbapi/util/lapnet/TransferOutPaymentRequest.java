package com.jdb.mbapi.transtermbapi.util.lapnet;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferOutPaymentRequest {
    private String frommember;
    private String fromuser;
    private String fromaccount;
    private String totype;
    private String toaccount;
    private String tomember;
    private String reference;
    private String time;
    private BigDecimal amount;
    private String ccy;
    private String purpose;
    private BigDecimal fee;
}
