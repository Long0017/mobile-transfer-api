package com.jdb.mbapi.transtermbapi.domain.v1;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class AccountListResponseResultV1 {


    private String accountNo;

    private String accountName;

    private String accountType;

    private String currency;

    private String custNo;
    
    private String bankCode;
    private String bankName;

}
