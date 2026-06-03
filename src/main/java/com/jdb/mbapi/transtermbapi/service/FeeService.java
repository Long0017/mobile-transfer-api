package com.jdb.mbapi.transtermbapi.service;

import com.jdb.mbapi.transtermbapi.model.req_res.AccNoReq;
import com.jdb.mbapi.transtermbapi.model.v2.feeAndRate.FeesRateReq;
import com.jdb.mbapi.transtermbapi.util.fee.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FeeService {

    @Value("${flexcube.params.tfr.body_prd}")
    String tfrProductCode;

    @Value("${flexcube.params.p2p.body_prd}")
    String ptpProductCode;

    @Value("${flexcube.params.lapnet.body_prd}")
    String lapProductCode;

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private FeeUtil feeUtil;

    public GetFeeRes getFee(AccNoReq accNoReq, String destCcy) {
        GetFeeRes getFeeRes = new GetFeeRes();
        try {
            GetFeeReq getFeeReq = new GetFeeReq();
            if (accNoReq.getTxnType().trim() == "P2P" || accNoReq.getTxnType().trim().equals("P2P")) {
                getFeeReq.setProCode(ptpProductCode);
            } else {
                if(accNoReq.getDestBankCode().toUpperCase().trim() == "JDB" || accNoReq.getDestBankCode().equalsIgnoreCase("JDB")){
                    getFeeReq.setProCode(tfrProductCode);
                }else{
                    getFeeReq.setProCode(lapProductCode);
                }
            }
            getFeeReq.setCustNo(accNoReq.getSourceCustNo());
            getFeeReq.setAccNo(accNoReq.getSourceAccountNo());
            getFeeReq.setCcy(accNoReq.getSourceCurrency());
            getFeeReq.setDestCcy(destCcy);

            getFeeRes = feeUtil.callGetFee(getFeeReq);

            loggingService.logDebug(accNoReq.getRequestId(), "GetFeeListService", "Debug get fee transaction", "Request data : " + getFeeReq + " , Response data :" + getFeeRes, "");

        } catch (Exception e) {
            e.printStackTrace();
            getFeeRes.setStatus(false);
            getFeeRes.setMessage("SERVICE UNAVAILABLE");
            loggingService.logError(accNoReq.getRequestId(), "GetFeeListService", "SERVICE UNAVAILABLE, get fee FAIL", e.getMessage(), "");
        }
        return getFeeRes;
    }
    public GetFeeRes getFeeV2(FeesRateReq req, String destCcy) {
        GetFeeRes getFeeRes = new GetFeeRes();
        try {
            GetFeeReq getFeeReq = new GetFeeReq();
            if (req.getType().trim() == "P2P" || req.getType().trim().equals("P2P")) {
                getFeeReq.setProCode(ptpProductCode);
            } else {
                if(req.getDestination().getBankCode().toUpperCase().trim() == "JDB" || req.getDestination().getBankCode().equalsIgnoreCase("JDB")){
                    getFeeReq.setProCode(tfrProductCode);
                }else{
                    getFeeReq.setProCode(lapProductCode);
                }
            }
            getFeeReq.setCustNo(req.getSource().getCif());
            getFeeReq.setAccNo(req.getSource().getNumber());
            getFeeReq.setCcy(req.getSource().getCurrency());
            getFeeReq.setDestCcy(destCcy);

            getFeeRes = feeUtil.callGetFee(getFeeReq);

            loggingService.logDebug(req.getRequestId(), "GetFeeListService", "Debug get fee transaction", "Request data : " + getFeeReq + " , Response data :" + getFeeRes, "");

        } catch (Exception e) {
            e.printStackTrace();
            getFeeRes.setStatus(false);
            getFeeRes.setMessage("SERVICE UNAVAILABLE");
            loggingService.logError(req.getRequestId(), "GetFeeListService", "SERVICE UNAVAILABLE, get fee FAIL", e.getMessage(), "");
        }
        return getFeeRes;
    }

}
