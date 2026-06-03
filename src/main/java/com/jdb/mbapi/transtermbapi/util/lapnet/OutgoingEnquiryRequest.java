package com.jdb.mbapi.transtermbapi.util.lapnet;

import lombok.Data;

@Data
public class OutgoingEnquiryRequest {
    private String frommember;
    private String fromuser;
    private String fromuserfullname="";
    private String fromaccount;
    private String fromaccounttype="";
    private String totype;
    private String toaccount;
    private String tomember;
    private String reference;
    private String time;
}
