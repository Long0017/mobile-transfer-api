package com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax;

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
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "TBL_LAND_TAX_DETAIL")
public class GetLandDetails {

	@Id
	@Column(name = "TRN_REF_NO")
	private String trnRefNo;

	@Column(name = "DOCUMENT_ID")
	private String documentId;

	@Column(name = "LAND_TYPE")
	private String landType;

	@Column(name = "LAND_AREA")
	private String landArea;

	@Column(name = "LAND_SUB_AREA")
	private String landSubArea;

	@Column(name = "LAND_CATEGORY")
	private String landCategory;

	@Column(name = "LAND_SUB_CATEGOTY")
	private String landSubCatogory;

	@Column(name = "SURFACE")
	private BigDecimal surFace;

	@Column(name = "TAX_AMOUNT")
	private BigDecimal taxAmount;

	@Column(name = "DESCRIPTION")
	private String desc;

	@Column(name = "TAX_RATE")
	private BigDecimal taxRate;

	@Column(name = "FINE_AMOUNT")
	private BigDecimal fineAmount;

	@Column(name = "FINE_NOTE")
	private String fineNote;

	@Column(name = "TAX_YEAR")
	private String taxYear;

}
