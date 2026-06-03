package com.jdb.mbapi.transtermbapi.model.v2.transfer;

import lombok.Data;

@Data
public class DestinationRes {
    private String cif;
    private String number;
    private String displayName;
    private String currency;
    private String bankName;
    private String bankCode;
}
