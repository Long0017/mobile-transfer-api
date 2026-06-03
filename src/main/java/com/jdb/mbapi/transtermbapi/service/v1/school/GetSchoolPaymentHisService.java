package com.jdb.mbapi.transtermbapi.service.v1.school;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.school.GetSchoolPaymentHis;
import com.jdb.mbapi.transtermbapi.repository.v1.school.GetSchoolPaymentHisRepo;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetSchoolPaymentHisService {

	@Autowired
	GetSchoolPaymentHisRepo getSchoolPaymentHisRepo;

	public GetSchoolPaymentHis getSchoolPaymentHistory(String trnRefNo) {
		return getSchoolPaymentHisRepo.getSchoolPaymentHis(trnRefNo);

	}
}
