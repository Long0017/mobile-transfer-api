package com.jdb.mbapi.transtermbapi.model.v2.Account;

import lombok.Data;

@Data
public class DestinationAccRes {
    private String cif;
    private String number;
    private String displayName;
    private String type;
    private String currency;
    private String bankName;
    private String bankCode;
}
