package com.jdb.mbapi.transtermbapi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.math.BigDecimal;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "TBL_MB_TRANSFER")
public class TxnHistory {

    @Id
    @Column(name = "TRN_REF_NO")
    private String refNo;

    @Column(name = "EXT_REF_NO")
    private String exReferenceNo;

    @Column(name = "FUNCTION_CODE")
    private String functionCode;

    @Column(name = "SOURCE_CUST_NO")
    private String sourceCustNo;

    @Column(name = "SOURCE_ACC")
    private String sourceAccountNo;

    @Column(name = "SOURCE_ACC_NAME")
    private String sourceAccountName;

    @Column(name = "SOURCE_CCY")
    private String sourceCurrency;

    @Column(name = "DEST_CUST_NO")
    private String destCustNo;

    @Column(name = "DEST_ACC")
    private String destAccountNo;

    @Column(name = "DEST_ACC_NAME")
    private String destAccountName;

    @Column(name = "DEST_CCY")
    private String destCurrency;

    @Column(name = "COMPANY_ID")
    private String companyId;

    @Column(name = "BILL_CODE")
    private String billCode;

    @Column(name = "BILL_NO")
    private String billNo;

    @Column(name = "BILL_NAME")
    private String billName;

    @Column(name = "BILL_DESC")
    private String billDesc;

    @Column(name = "PROVINCE_ID")
    private String provinceId;

    @Column(name = "SOURCE_TRN_AMOUNT")
    private BigDecimal txnAmount;

    @Column(name = "LCY_AMT")
    private BigDecimal txnLcyAmount;

    @Column(name = "FEE_AMT")
    private BigDecimal feeAmount;

    @Column(name = "FEE_LCY_AMT")
    private BigDecimal feeLcyAmount;

    @Column(name = "MEMO")
    private String memo;

    @Column(name = "IMG_URL")
    private String imgUrl;

    @Column(name = "MAKER_STAMP")
    private String txnDateTime;
}
