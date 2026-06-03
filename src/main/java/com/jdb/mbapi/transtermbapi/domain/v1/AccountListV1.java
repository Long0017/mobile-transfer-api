package com.jdb.mbapi.transtermbapi.domain.v1;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "VW_ACC_TXN_LIST")
public class AccountListV1 {

    @Id
    @Column(name = "CUST_AC_NO")
    private String accountNo;

    @Column(name = "AC_DESC")
    private String accountName;

    @Column(name = "ACCOUNT_TYPE")
    private String accountType;

    @Column(name = "CCY")
    private String currency;

    @Column(name = "CUST_NO")
    private String custNo;
    
    //private String bankCode;
    //private String bankName;

}
