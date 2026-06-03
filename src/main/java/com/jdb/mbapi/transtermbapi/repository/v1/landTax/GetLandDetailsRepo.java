package com.jdb.mbapi.transtermbapi.repository.v1.landTax;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax.GetLandDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface GetLandDetailsRepo extends JpaRepository<GetLandDetails, String> {
	
	@Query(value = "SELECT * FROM TBL_LAND_TAX_DETAIL WHERE TRN_REF_NO=?1 and DOCUMENT_ID=?2",nativeQuery = true)
	 List<GetLandDetails> getLandDetails(String trnRef,String docId);

}
