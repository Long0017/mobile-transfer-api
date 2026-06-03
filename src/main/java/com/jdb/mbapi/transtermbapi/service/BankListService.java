package com.jdb.mbapi.transtermbapi.service;

import com.jdb.mbapi.transtermbapi.domain.BankList;
import com.jdb.mbapi.transtermbapi.model.req_res.BankListReq;
import com.jdb.mbapi.transtermbapi.repository.BankListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BankListService {

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private BankListRepository bankListRepository;

    public List<BankList> getBankList(BankListReq bankListReq){
        List<BankList> bankLists = new ArrayList<>();
        try {
            bankLists = bankListRepository.findAllOpen();
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(bankListReq.getRequestId(), "GetBankList", "SERVICE UNAVAILABLE, get GetBankList FAIL", e.getMessage(), "");
        }
        return bankLists;
    }
    

    public List<BankList> getBankListCN(BankListReq bankListReq){
        List<BankList> bankLists = new ArrayList<>();
        try {
            bankLists = bankListRepository.findAllOpenCN();
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(bankListReq.getRequestId(), "GetBankList", "SERVICE UNAVAILABLE, get GetBankList FAIL", e.getMessage(), "");
        }
        return bankLists;
    }

    public List<BankList> getBankListLA(BankListReq bankListReq){
        List<BankList> bankLists = new ArrayList<>();
        try {
            bankLists = bankListRepository.findAllOpenLA();
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(bankListReq.getRequestId(), "GetBankList", "SERVICE UNAVAILABLE, get GetBankList FAIL", e.getMessage(), "");
        }
        return bankLists;
    }

    public List<BankList> getBankListTH(BankListReq bankListReq){
        List<BankList> bankLists = new ArrayList<>();
        try {
            bankLists = bankListRepository.findAllOpenTH();
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(bankListReq.getRequestId(), "GetBankList", "SERVICE UNAVAILABLE, get GetBankList FAIL", e.getMessage(), "");
        }
        return bankLists;
    }
    
    
    
    
    

    public BankList getBankByBankCode(String requestId, String bankCode){
        BankList bankInfo = new BankList();
        try {
            bankInfo = bankListRepository.findBankOpen(bankCode);
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(requestId, "GetBankInfo", "SERVICE UNAVAILABLE, get GetBankInfo FAIL", e.getMessage(), "");
        }
        return bankInfo;
    }
    
    public BankList getBankByBankCodeLA(String requestId, String bankCode){
        BankList bankInfo = new BankList();
        try {
            bankInfo = bankListRepository.findBankOpenLA(bankCode);
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(requestId, "GetBankInfo", "SERVICE UNAVAILABLE, get GetBankInfo FAIL", e.getMessage(), "");
        }
        return bankInfo;
    }
    
    public BankList getBankByBankCodeTH(String requestId, String bankCode){
        BankList bankInfo = new BankList();
        try {
            bankInfo = bankListRepository.findBankOpenTH(bankCode);
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(requestId, "GetBankInfo", "SERVICE UNAVAILABLE, get GetBankInfo FAIL", e.getMessage(), "");
        }
        return bankInfo;
    }
    
    public BankList getBankByBankCodeCN(String requestId, String bankCode){
        BankList bankInfo = new BankList();
        try {
            bankInfo = bankListRepository.findBankOpenCN(bankCode);
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(requestId, "GetBankInfo", "SERVICE UNAVAILABLE, get GetBankInfo FAIL", e.getMessage(), "");
        }
        return bankInfo;
    }
    public BankList getBankByBankCodeRU(String requestId, String bankCode){
        BankList bankInfo = new BankList();
        try {
            bankInfo = bankListRepository.findBankOpenRU(bankCode);
        }catch (Exception e){
            e.printStackTrace();
            loggingService.logError(requestId, "GetBankInfo", "SERVICE UNAVAILABLE, get GetBankInfo FAIL", e.getMessage(), "");
        }
        return bankInfo;
    }
}
