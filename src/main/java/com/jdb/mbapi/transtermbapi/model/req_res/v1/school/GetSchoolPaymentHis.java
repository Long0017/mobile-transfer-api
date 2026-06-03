package com.jdb.mbapi.transtermbapi.model.req_res.v1.school;

import java.math.BigDecimal;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "VW_GET_STUDENT_PAYMENT_HISTORY")
public class GetSchoolPaymentHis {
	@Id
	@Column(name = "TRN_REF_NO")
	private String trnRefNo;
	
	@Column(name = "ST_ID")
	private String studentId;
	
	@Column(name = "ST_FULLNAME")
	private String studentName;
	
	@Column(name = "BRAN_NAME")
	private String branchName;
	
	@Column(name = "ST_YEAR")
	private String studentYear;
	
	@Column(name = "ST_CLASS")
	private String studentClass;
	
	@Column(name = "ST_TERM")
	private String studentTerm;
	
	@Column(name = "SCHOOL_CODE")
	private String schoolCode;
	
	@Column(name = "MONEY")
	private BigDecimal registerAmount =BigDecimal.ZERO;
	
	@Column(name = "MONEY_DOR")
	private BigDecimal domitoryAmount=BigDecimal.ZERO;

	
}
