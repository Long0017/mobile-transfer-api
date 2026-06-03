package com.jdb.mbapi.transtermbapi.repository.v1.school;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.school.GetSchoolPaymentHis;

@Repository
public interface GetSchoolPaymentHisRepo extends JpaRepository<GetSchoolPaymentHis, String> {

	@Query(value = "select * from vw_get_student_payment_history where trn_ref_no=?1", nativeQuery = true)
	 GetSchoolPaymentHis getSchoolPaymentHis(String trnRefNo);
}
