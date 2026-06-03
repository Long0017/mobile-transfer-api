package com.jdb.mbapi.transtermbapi.service.v1;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.GetDestNameResV1;
import com.jdb.mbapi.transtermbapi.repository.v1.GetDestNameRepoV1;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetDestNameServiceV1 {

	@Autowired
	GetDestNameRepoV1 destNameRepoV1;

	public GetDestNameResV1 GetDestName(String funtionCode, String company_id, String prod_ids, String languages,String refNo) {
		return destNameRepoV1.GetDestName(funtionCode, company_id, prod_ids, languages,refNo);

	}
}
