package com.jdb.mbapi.transtermbapi.cach;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckTransferRequest implements Serializable {
	
	private static final long serialVersionUID = 1L;


	@Id
	private String requestId;

	
	private String txnType; 


	private String sourceCustNo;

	
	private String sourceAccountNo;

	
	private String sourceAccountName;

	
	private String sourceCurrency;


	private String exReferenceNo;

	
	private String destBankCode;

	private String destCustNo;


	private String destAccountNo;

	
	private String destAccountName;


	private String destCurrency;


	private BigDecimal txnAmount;


	private BigDecimal feeAmount;

	
	private String memo;

	private String imgUrl;
	

	private String language;
}
