package com.jdb.mbapi.transtermbapi.domain;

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
@Table(name = "TBL_MB_BANKLIST")
public class BankList {

    @Id
    @Column(name = "BANK_SHORT_NAME")
    private String bankCode;

    @Column(name = "BANK_NAME")
    private String bankFullName;

}
