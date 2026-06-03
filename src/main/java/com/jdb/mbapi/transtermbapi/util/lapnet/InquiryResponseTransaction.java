package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.math.BigInteger;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InquiryResponseTransaction {
    private BigInteger id;
    private String result;
    private String time;
    private String accountname;
    private String accountccy;
    private String accountlocation;
    private String accountphone;
    private String invoice;
    private String terminal;
    private BigDecimal amount;
    private String purpose;
    private String purposerequired;

    
}
