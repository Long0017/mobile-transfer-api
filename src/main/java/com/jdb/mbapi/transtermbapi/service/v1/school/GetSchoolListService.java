package com.jdb.mbapi.transtermbapi.service.v1.school;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.school.GetSchoolList;
import com.jdb.mbapi.transtermbapi.repository.v1.school.GetSchoolListRepo;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetSchoolListService {

	@Autowired
	GetSchoolListRepo getSchoolListRepo;

	public GetSchoolList getSchoolLists(String schoolCode, String language) {
		return getSchoolListRepo.getSchoolList(schoolCode, language);

	}
}
