package com.jdb.mbapi.transtermbapi.util.lapnet;

import java.math.BigInteger;

import lombok.Data;

@Data
public class InquiryRequest {
    private BigInteger id;
    private String frommember;
    private String fromuser;
    private String fromaccount;
    private String totype;
    private String toaccount;
    private String tomember;
    private String reference;
    private String time;

}
