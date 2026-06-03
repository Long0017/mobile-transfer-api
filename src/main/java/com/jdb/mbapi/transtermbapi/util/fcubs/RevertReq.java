package com.jdb.mbapi.transtermbapi.util.fcubs;

import lombok.Data;

@Data
public class RevertReq {
    private String requestId;
    private String functionCode;
    private String trnRefNo;
    private String extRefNo;
    private String companyId;
    private String billCode;
    private String billNo;
    private String billName;
    private String billDesc;
    private String provinceId;
    private String remark;
}
