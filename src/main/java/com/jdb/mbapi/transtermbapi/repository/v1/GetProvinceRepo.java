package com.jdb.mbapi.transtermbapi.repository.v1;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.GetProvinceRes;

@Repository

public interface   GetProvinceRepo extends JpaRepository<GetProvinceRes, String> {

	@Query(value = "  SELECT pro_id,pro_name_en as PRO_NAME from vw_wt_province_list where pro_id=?1", nativeQuery = true)
	 GetProvinceRes getProdNameEN(String proId);
	
	@Query(value = "  SELECT pro_id,pro_name_la as PRO_NAME from vw_wt_province_list where pro_id=?1", nativeQuery = true)
	 GetProvinceRes getProdNameLA(String proId);
	
	@Query(value = "  SELECT pro_id,pro_name_th as PRO_NAME from vw_wt_province_list where pro_id=?1", nativeQuery = true)
	 GetProvinceRes getProdNameTH(String proId);
	
	@Query(value = "  SELECT pro_id,pro_name_cn as PRO_NAME from vw_wt_province_list where pro_id=?1", nativeQuery = true)
	 GetProvinceRes getProdNameCN(String proId);
}
