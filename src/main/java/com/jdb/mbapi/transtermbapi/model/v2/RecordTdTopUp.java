package com.jdb.mbapi.transtermbapi.model.v2;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "TBL_MB_TRANSFER")
public class RecordTdTopUp {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "sequence")
    @SequenceGenerator(name = "sequence", sequenceName = "TBL_MB_TRANSFER_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "MAKER_STAMP")
    private String makerStamp;

    @Column(name = "TITLE")
    private String title;

    @Column(name = "PRODUCT_CODE")
    private String productCode;

    @Column(name = "CHARGE_COMPONENT")
    private String chgComp;

    @Column(name = "EXT_REF_NO")
    private String extRefNo;

    @Column(name = "TRN_REF_NO")
    private String trnRefNo;

    @Column(name = "BRN")
    private String brn;

    @Column(name = "SOURCE_BRN")
    private String txnBrn;

    @Column(name = "SOURCE_CUST_NO")
    private String txnCustNo;

    @Column(name = "SOURCE_ACC_NAME")
    private String txnAccName;

    @Column(name = "SOURCE_ACC")
    private String txnAcc;

    @Column(name = "SOURCE_CCY")
    private String txnCcy;

    @Column(name = "SOURCE_TRN_AMOUNT")
    private BigDecimal txnAmt;

    @Column(name = "DEST_BRN")
    private String offsetBrn;

    @Column(name = "DEST_CUST_NO")
    private String offsetCustNo;

    @Column(name = "DEST_ACC_NAME")
    private String offsetAccName;

    @Column(name = "DEST_ACC")
    private String offsetAcc;

    @Column(name = "DEST_CCY")
    private String offsetCcy;

    @Column(name = "DEST_TRN_AMOUNT")
    private BigDecimal offsetAmt;

    @Column(name = "LCY_AMT")
    private BigDecimal lcyAmt;

    @Column(name = "FEE_AMT")
    private BigDecimal feeAmt;

    @Column(name = "FEE_LCY_AMT")
    private BigDecimal feeLcyAmt;

    @Column(name = "X_RATE")
    private BigDecimal xRate;

    @Column(name = "LCY_RATE")
    private BigDecimal lcyXrate;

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

    @Column(name = "NARRATIVE")
    private String narrative;

    @Column(name = "MEMO")
    private String memo;

    @Column(name = "REMARK")
    private String remark;

    @Column(name = "IMG_URL")
    private String imgUrl;

    @Column(name = "FUNCTION_CODE")
    private String functionCode;

    @Column(name = "REQUESTID")
    private String requestId;
}
