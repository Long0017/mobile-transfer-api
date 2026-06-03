package com.jdb.mbapi.transtermbapi.service;

import com.jdb.mbapi.transtermbapi.domain.AccountList;
import com.jdb.mbapi.transtermbapi.model.req_res.AccNoReq;
import com.jdb.mbapi.transtermbapi.repository.AccountListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AccountListService {

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private AccountListRepository accountListRepository;



    public AccountList getAccListByAcc(String functionName, AccNoReq accNoReq){
        AccountList accountList = new AccountList();
        try {
            accountList = accountListRepository.findAccByAccNo(accNoReq.getDestAccountNo());

        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(accNoReq.getRequestId(), functionName, "SERVICE UNAVAILABLE, get getAccListByAcc FAIL", "Request data : " + accNoReq + " , Error : " + e.getMessage(), "");
        }
        return accountList;
    }


    public List<AccountList> getAccListByCust(String functionName, AccNoReq accNoReq){
        List<AccountList> accountLists = new ArrayList<>();
        try {
            accountLists = accountListRepository.findAccByCustNo(accNoReq.getDestAccountNo(), accNoReq.getSourceCurrency());
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(accNoReq.getRequestId(), functionName, "SERVICE UNAVAILABLE, get getAccListByCust FAIL", "Request data : " + accNoReq + " , Error : " + e.getMessage(), "");
        }
        return accountLists;
    }


}
