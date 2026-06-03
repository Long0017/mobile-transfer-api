package com.jdb.mbapi.transtermbapi.model.req_res.v1;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
@Entity
@Data
@Table(name = "VW_WT_PROVINCE_LIST")
public class GetProvinceRes {
	@Id
	@Column(name = "PRO_ID")
	private String proId;
	
	@Column(name = "PRO_NAME")
	private String proName;
}
