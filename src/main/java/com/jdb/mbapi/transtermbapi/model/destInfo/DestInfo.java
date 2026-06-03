package com.jdb.mbapi.transtermbapi.model.destInfo;

import lombok.Data;

@Data
public class DestInfo {
    private Integer status;
    private String message;
    private String accountNo;
    private String accountName;
    private String accountType;
    private String currency;
    private String custNo;
}
