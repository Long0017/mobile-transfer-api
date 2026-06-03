package com.jdb.mbapi.transtermbapi.service.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdb.mbapi.transtermbapi.domain.v1.AccountListV1;
import com.jdb.mbapi.transtermbapi.model.req_res.AccNoReq;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.AccNoReqV1;
import com.jdb.mbapi.transtermbapi.model.v2.Account.AccNoReqV2;
import com.jdb.mbapi.transtermbapi.repository.v1.AccountListRepositoryV1;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)

public class AccountListServiceV1 {

	@Autowired
	private LoggingService loggingService;

	@Autowired
	private AccountListRepositoryV1 accountListRepository;

	@Autowired
	ObjectMapper jsonMapper;

	public AccountListV1 getAccListByAcc(String functionName, AccNoReq accNoReq) {
		AccountListV1 accountList = new AccountListV1();
		try {
			accountList = accountListRepository.findAccByAccNo(accNoReq.getDestAccountNo());

		} catch (Exception e) {
			e.printStackTrace();
			loggingService.logError(accNoReq.getRequestId(), functionName,
					"SERVICE UNAVAILABLE, get getAccListByAcc FAIL",
					"Request data : " + accNoReq + " , Error : " + e.getMessage(), "");
		}
		return accountList;
	}

	public List<AccountListV1> getAccListByCust(String functionName, AccNoReqV1 accNoReq) {
		List<AccountListV1> accountLists = new ArrayList<AccountListV1>();
		loggingService.logInfo(accNoReq.getRequestId(), functionName, "accountLists", "Request", accNoReq);
		try {
			if (accNoReq.getSourceCurrency().equalsIgnoreCase("LAK")) {
				accountLists = accountListRepository.findAccByCustNoSoureLAK(accNoReq.getDestAccountNo(),
						accNoReq.getSourceCurrency());
			} else {
				accountLists = accountListRepository.findAccByCustNo(accNoReq.getDestAccountNo(),
						accNoReq.getSourceCurrency());
			}

		} catch (Exception e) {
			e.printStackTrace();
			loggingService.logError(accNoReq.getRequestId(), functionName,
					"SERVICE UNAVAILABLE, get getAccListByCust FAIL",
					"Request data : " + accNoReq + " , Error : " + e.getMessage(), "");
		}
		return accountLists;
	}

	public List<AccountListV1> getAccListByCustV2(String functionName, AccNoReqV2 accNoReq) {
		List<AccountListV1> accountLists = new ArrayList<AccountListV1>();
		loggingService.logInfo(accNoReq.getRequestId(), functionName, "accountLists", "Request", accNoReq);
		try {
			if (accNoReq.getSource().getCurrency().equalsIgnoreCase("LAK")) {
				accountLists = accountListRepository.findAccByCustNoSoureLAK(accNoReq.getDestination().getNumber(),
						accNoReq.getSource().getCurrency());
			} else {
				accountLists = accountListRepository.findAccByCustNo(accNoReq.getDestination().getNumber(),
						accNoReq.getSource().getCurrency());
			}

		} catch (Exception e) {
			e.printStackTrace();
			loggingService.logError(accNoReq.getRequestId(), functionName,
					"SERVICE UNAVAILABLE, get getAccListByCust FAIL",
					"Request data : " + accNoReq + " , Error : " + e.getMessage(), "");
		}
		return accountLists;
	}

}
