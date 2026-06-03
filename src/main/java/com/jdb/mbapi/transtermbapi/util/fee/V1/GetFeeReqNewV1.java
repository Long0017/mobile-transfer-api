package com.jdb.mbapi.transtermbapi.util.fee.V1;

import lombok.Data;

@Data
public class GetFeeReqNewV1 {
    private String requestId;
    private String proCode;
    private String custNo;
    private String accNo;
    private String ccy;
    private String destCcy;
}
