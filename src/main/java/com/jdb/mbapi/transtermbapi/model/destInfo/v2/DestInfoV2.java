package com.jdb.mbapi.transtermbapi.model.destInfo.v2;

import lombok.Data;

@Data
public class DestInfoV2 {
    private Integer status;
    private String message;
    private String accountNo;
    private String accountName;
    private String accountType;
    private String currency;
    private String custNo;
    private String bankCode;
    private String bankName;
    private String accountClass;
    private String sourceBranch;
    private String destBranch;
}
