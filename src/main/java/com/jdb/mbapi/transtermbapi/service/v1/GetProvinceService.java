package com.jdb.mbapi.transtermbapi.service.v1;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.GetProvinceRes;
import com.jdb.mbapi.transtermbapi.repository.v1.GetProvinceRepo;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetProvinceService {

	@Autowired
	GetProvinceRepo getProvinceRepo;
	public GetProvinceRes getProvinceEN(String proId) {
		return getProvinceRepo.getProdNameEN(proId);
	}
	
	public GetProvinceRes getProvinceLA(String proId) {
		return getProvinceRepo.getProdNameLA(proId);
	}
	public GetProvinceRes getProvinceTH(String proId) {
		return getProvinceRepo.getProdNameTH(proId);
	}
	public GetProvinceRes getProvinceCN(String proId) {
		return getProvinceRepo.getProdNameCN(proId);
	}
}
