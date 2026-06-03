package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.math.BigInteger;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransferTransactionOutPaymentRequest {
	private BigInteger id;
	private String messagetype=null;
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
