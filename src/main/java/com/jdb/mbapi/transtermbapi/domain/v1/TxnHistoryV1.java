package com.jdb.mbapi.transtermbapi.domain.v1;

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
public class TxnHistoryV1 {

	@Id
	@Column(name = "TRN_REF_NO")
	private String refNo;

	@Column(name = "REQUESTID")
	private String exReferenceNo;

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
	
	@Column(name = "DEST_TRN_AMOUNT")
	private BigDecimal destAmount;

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

	@Column(name = "REMARK")
	private String remark;

	@Column(name = "FUNCTION_CODE")
	private String functionCode;

	@Column(name = "CARD_TYPE")
	private String cardType;

	@Column(name = "CARD_DES")
	private String cardDes;

	@Column(name = "BILL_NUMBER")
	private String billNumber;
	
	@Column(name = "COL_00")
	private String col_00;
	
	@Column(name = "COL_01")
	private String col_01;
	
	@Column(name = "COL_02")
	private String col_02;
	
	@Column(name = "COL_03")
	private String col_03;
	
	@Column(name = "COL_04")
	private String col_04;
	
	@Column(name = "COL_05")
	private String col_05;

	@Column(name = "COL_06")
	private String col_06;
	
	@Column(name = "COL_07")
	private String col_07;
	
	@Column(name = "COL_08")
	private String col_08;
	
	@Column(name = "COL_09")
	private String col_09;
	
	@Column(name = "COL_10")
	private String col_10;
	
	
}
