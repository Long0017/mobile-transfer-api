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
@Table(name = "TBL_LAND_TAX_INFO")
public class GetLandTaxInfo {
	@Id
	@Column(name = "TRN_REF_NO")
	private String trnRefNo;

	@Column(name = "DOCUMENT_ID")
	private String documentId;

	@Column(name = "OWNER_NAME")
	private String ownerName;

	@Column(name = "VILLAGE_ID")
	private String villageId;

	@Column(name = "VILLAGE_NAME")
	private String villageName;

	@Column(name = "CITY_ID")
	private String cityId;

	@Column(name = "CITY_NAME")
	private String cityName;

	@Column(name = "PRO_ID")
	private String proId;

	@Column(name = "PRO_NAME")
	private String proName;

	@Column(name = "MAP_NO")
	private String mapNo;

	@Column(name = "MAP_SEQ_NO")
	private String seqNo;

	@Column(name = "TAX_YEAR")
	private String taxYear;

	@Column(name = "TOTAL_TAX")
	private BigDecimal totalTax;

	@Column(name = "TOTAL_FINE")
	private BigDecimal totalFine;

	@Column(name = "SN")
	private String sn;

	@Column(name = "BARCODE")
	private String barCode;

}
