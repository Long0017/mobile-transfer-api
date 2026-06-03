package com.jdb.mbapi.transtermbapi.repository.v1.landTax;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax.GetLandTaxInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository

public interface GetLandTaxInfoRepo extends JpaRepository<GetLandTaxInfo, String> {
	@Query(value = "SELECT * FROM TBL_LAND_TAX_INFO WHERE TRN_REF_NO=?1",nativeQuery = true)
	 GetLandTaxInfo getLandTaxInfo(String trnRefNo);
}
