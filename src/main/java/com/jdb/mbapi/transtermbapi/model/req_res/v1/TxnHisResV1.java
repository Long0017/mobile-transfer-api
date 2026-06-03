package com.jdb.mbapi.transtermbapi.model.req_res.v1;

import com.jdb.mbapi.transtermbapi.model.lvi.Insurance;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax.PayAbleTaxDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TxnHisResV1 {
	private String functionCode;
	private String txnDateTime;
	private String refNo;
	private String exReferenceNo;
	private String sourceCustNo;
	private String sourceAccountNo;
	private String sourceAccountName;
	private String sourceCurrency;
	private String destCustNo;
	private String billCode;
	private String billId; // tax id payment
	private String billNo;
	private String billName;
	private String billCurrency;
	private String provinceId;
	private BigDecimal txnAmount;
	private BigDecimal txnLcyAmount;
	private BigDecimal feeAmount;
	private BigDecimal feeLcyAmount;
	private String memo;
	private String imgUrl;

	private String sourceBankName;
	private String destName;

	private String studentId;
	private String studentName;
	private String branchName;
	private String studentYear;
	private String studentClass;
	private String studentTerm;
	private BigDecimal registerAmount = BigDecimal.ZERO;
	private BigDecimal domitoryAmount = BigDecimal.ZERO;
	private String schoolCode;
	private String schoolName;

	private String plateNo = "";
	private String plateType = "";
	private String plateName = "";
	private String vhcType = "";
	private String vhcTypeName = "";
	private String vhcBrand = "";
	private String cc = "";
	private String modelNo = "";
	private String chassicNo = "";
	private String engNo = "";
	private String feeYear = "";
	private BigDecimal fineAmount=BigDecimal.ZERO;

	// todo ---Land Tax---
	private String landSn = "";
	private String landBarCode = "";
	private String landMapNo = "";
	private String landMapSeqNo = "";
	private String landDocumentId = "";
	private String landOwnerName = "";
	private String provinceName = "";
	private String cityId = "";
	private String cityName = "";
	private String villageId = "";
	private String villageName = "";
	private String landTaxYear = "";
	private BigDecimal totalLandTax = BigDecimal.ZERO;
	private BigDecimal totalLandFine = BigDecimal.ZERO;
	private List<PayAbleTaxDetail> landTaxDetails = List.of();

    //todo ---Insurance---
    private Insurance insurance;



}
