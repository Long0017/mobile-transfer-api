package com.jdb.mbapi.transtermbapi.model.destInfo.v1;

import lombok.Data;

@Data
public class DestInfoV1 {
    private Integer status;
    private String message;
    private String accountNo;
    private String accountName;
    private String accountType;
    private String currency;
    private String custNo;
    private String bankCode;
    private String bankName;
    private Object feeList;
}
