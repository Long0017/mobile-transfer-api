package com.jdb.mbapi.transtermbapi.util.fee;

import lombok.Data;

@Data
public class GetFeeReq {
    private String requestId;
    private String proCode;
    private String custNo;
    private String accNo;
    private String ccy;
    private String destCcy;
}
