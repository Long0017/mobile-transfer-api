package com.jdb.mbapi.transtermbapi.service.v1;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.TxnReqV1;
import com.jdb.mbapi.transtermbapi.model.v2.transfer.TxnReqV2;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import com.jdb.mbapi.transtermbapi.util.fcubs.*;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
@Slf4j
public class JdbTransferServiceV1 {

    @Value("${flexcube.params.tfr.body_prd}")
    String tfrProductCode;

    @Value("${flexcube.params.tfr.chargecomp}")
    String tfrFeeChargeComp;

    @Value("${flexcube.params.p2p.body_prd}")
    String ptpProductCode;

    @Value("${flexcube.params.p2p.chargecomp}")
    String ptpFeeChargeComp;

    @Value("${flexcube.params.lapnet.body_prd}")
    String lapProductCode;

    @Value("${flexcube.params.lapnet.chargecomp}")
    String lapFeeChargeComp;

    @Value("${flexcube.params.lapnet.gl_no}")
    String lapGl;

    @Value("${flexcube.params.lapnet.gl_ccy}")
    String lapGlCcy;

    @Value("${func_code}")
    String funcCode;

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private FcubsUtil fcubsUtil;

    public TransferRes jdbCreateTxn(String functionName, TxnReqV1 txnReq) {
        TransferRes transferRes = new TransferRes();

        // date request fc service
        TransferReq transferReq =new TransferReq();

        try {

            if ( txnReq.getTxnType().trim().equals("P2P")){

                String narrative = "Mobile P2P: From |"+ txnReq.getSourceAccountNo() +" |"+ txnReq.getSourceAccountName() +" |To | "+ txnReq.getDestAccountNo() +" |"+ txnReq.getDestAccountName() +" |"+ txnReq.getMemo();

                transferReq.setPrd(ptpProductCode);
                transferReq.setChgComp(ptpFeeChargeComp);
                transferReq.setOffsetAcc(txnReq.getDestAccountNo());
                transferReq.setNarrative(narrative.length()>120 ?narrative.substring(0,120):narrative);
                transferReq.setOffsetCcy(txnReq.getDestCurrency());
            }else {
                if ( txnReq.getDestBankCode().equalsIgnoreCase("JDB")){

                    String narrative = "Mobile Funds Transfer: From |"+ txnReq.getSourceAccountName() +" |To |"+ txnReq.getDestAccountName() +" |"+ txnReq.getMemo();
                    transferReq.setPrd(tfrProductCode);
                    transferReq.setChgComp(tfrFeeChargeComp);
                    transferReq.setOffsetAcc(txnReq.getDestAccountNo());
                    transferReq.setNarrative(narrative.length()>120 ?narrative.substring(0,120):narrative);
                    transferReq.setOffsetCcy(txnReq.getDestCurrency());
                }else {
                    String narrative = "LMPS TRANSFER |"+lapProductCode +" |"+ txnReq.getDestBankCode() +" |"+ txnReq.getDestAccountNo() +" |"+ txnReq.getDestAccountName() +" |"+ txnReq.getDestCurrency() +" |"+ txnReq.getMemo()+" |"+timeNow();
                    transferReq.setPrd(lapProductCode);
                    transferReq.setChgComp(lapFeeChargeComp);
                    transferReq.setOffsetAcc(lapGl);
                    transferReq.setOffsetCcy(txnReq.getDestCurrency());
                    transferReq.setNarrative(narrative.length()>120 ?narrative.substring(0,120):narrative);
                    transferReq.setBillNo(txnReq.getDestAccountNo());
                    transferReq.setBillName(txnReq.getDestAccountName());
                }

            }

            transferReq.setRequestId(txnReq.getExReferenceNo());
            transferReq.setTxnAcc(txnReq.getSourceAccountNo());
            transferReq.setTxnCcy(txnReq.getSourceCurrency());
            transferReq.setTxnAmt(txnReq.getTxnAmount());
            transferReq.setChtAmt(txnReq.getFeeAmount());
            transferReq.setMemo(txnReq.getMemo());
            transferReq.setImgUrl(txnReq.getImgUrl());
            transferReq.setOffsetCustNo(txnReq.getDestCustNo());
            transferReq.setCompanyId(txnReq.getDestBankCode());
            transferReq.setFunctionCode(funcCode);

           // log.info("transferReq: {}",transferReq);
           
            transferRes = fcubsUtil.callCreate(transferReq);
           
           // log.info("transferRes: {}",transferRes);

            loggingService.logDebug(txnReq.getRequestId(), functionName, "Debug create transaction", "Request data : " + transferReq + " , Response data :" + transferRes, "");

        } catch (Exception e) {
            e.printStackTrace();
            transferRes.setStatus(false);
            transferRes.setMessage("SERVICE UNAVAILABLE");
            loggingService.logError(txnReq.getRequestId(), functionName, "SERVICE UNAVAILABLE, CREATE TRANSACTION  FAIL", "Request data : " + transferReq +" , Error :" + e.getMessage(), "");
        }
        return transferRes;
    }
    public TransferRes jdbCreateTxnV2(String functionName, TxnReqV2 txnReq) {
        TransferRes transferRes = new TransferRes();

        // date request fc service
        TransferReq transferReq =new TransferReq();

        try {

            if (txnReq.getType().trim().equals("P2P")){

                String narrative = "Mobile P2P: From |"+ txnReq.getSource().getNumber() +" |"+ txnReq.getSource().getDisplayName() +" |To | "+ txnReq.getDestination().getNumber() +" |"+ txnReq.getDestination().getDisplayName() +" |"+ txnReq.getPurpose();

                transferReq.setPrd(ptpProductCode);
                transferReq.setChgComp(ptpFeeChargeComp);
                transferReq.setOffsetAcc(txnReq.getDestination().getNumber());
                transferReq.setNarrative(narrative.length()>120 ?narrative.substring(0,120):narrative);
                transferReq.setOffsetCcy(txnReq.getDestination().getCurrency());
            }else {
                if (txnReq.getDestination().getBankCode().equalsIgnoreCase("JDB")){

                    String narrative = "Mobile Funds Transfer: From |"+ txnReq.getSource().getDisplayName() +" |To |"+ txnReq.getDestination().getDisplayName() +" |"+ txnReq.getPurpose();
                    transferReq.setPrd(tfrProductCode);
                    transferReq.setChgComp(tfrFeeChargeComp);
                    transferReq.setOffsetAcc(txnReq.getDestination().getNumber());
                    transferReq.setNarrative(narrative.length()>120 ?narrative.substring(0,120):narrative);
                    transferReq.setOffsetCcy(txnReq.getDestination().getCurrency());
                }else {
                    String narrative = "LMPS TRANSFER |"+lapProductCode +" |"+ txnReq.getDestination().getBankCode() +" |"+ txnReq.getDestination().getNumber() +" |"+ txnReq.getDestination().getDisplayName() +" |"+ txnReq.getDestination().getCurrency() +" |"+ txnReq.getPurpose();
                    transferReq.setPrd(lapProductCode);
                    transferReq.setChgComp(lapFeeChargeComp);
                    transferReq.setOffsetAcc(lapGl);
                    transferReq.setOffsetCcy(txnReq.getDestination().getCurrency());
                    transferReq.setNarrative(narrative.length()>120 ?narrative.substring(0,120):narrative);
                    transferReq.setBillNo(txnReq.getDestination().getNumber());
                    transferReq.setBillName(txnReq.getDestination().getDisplayName());
                }

            }

            transferReq.setRequestId(txnReq.getExternalReference());
            transferReq.setTxnAcc(txnReq.getSource().getNumber());
            transferReq.setTxnCcy(txnReq.getSource().getCurrency());
            transferReq.setTxnAmt(new BigDecimal(txnReq.getAmount().getAmount()));
            transferReq.setChtAmt(new BigDecimal(txnReq.getFee().getAmount()));
            transferReq.setMemo(txnReq.getPurpose());
            transferReq.setImgUrl(txnReq.getImgUrl());
            transferReq.setOffsetCustNo(txnReq.getDestination().getCif());
            transferReq.setCompanyId(txnReq.getDestination().getBankCode());
            transferReq.setFunctionCode(funcCode);

            // log.info("transferReq: {}",transferReq);

            transferRes = fcubsUtil.callCreate(transferReq);

            // log.info("transferRes: {}",transferRes);

            loggingService.logDebug(txnReq.getRequestId(), functionName, "Debug create transaction", "Request data : " + transferReq + " , Response data :" + transferRes, "");

        } catch (Exception e) {
            e.printStackTrace();
            transferRes.setStatus(false);
            transferRes.setMessage("SERVICE UNAVAILABLE");
            loggingService.logError(txnReq.getRequestId(), functionName, "SERVICE UNAVAILABLE, CREATE TRANSACTION  FAIL", "Request data : " + transferReq +" , Error :" + e.getMessage(), "");
        }
        return transferRes;
    }

    public RevertRes revertTxn(String requestId, String functionName, RevertReq revertReq) {
        RevertRes revertRes = new RevertRes();

        try {

            revertReq.setFunctionCode(funcCode);

            // call fc service and response
            revertRes = fcubsUtil.callReverse(revertReq);

            loggingService.logDebug(requestId, functionName, "Debug revert transaction", "Request data : " + revertReq + " , Response data :" + revertRes, "");

            if (revertRes.getStatus()){
                loggingService.logInfo(requestId, functionName, "Revert Success", "Request data : " + revertReq + " , Response data :" + revertRes, "");
            }else {
                loggingService.logError(requestId, functionName, "Revert fail", "Request data : " + revertReq + " , Response data :" + revertRes, "");
            }

        } catch (Exception e) {
            e.printStackTrace();
            revertRes.setStatus(false);
            revertRes.setMessage("SERVICE UNAVAILABLE");
            loggingService.logError(requestId, "FcRevertTxn", "99", "service unavailable", "revertReq data: " + revertReq.toString() + "Error : "+e.getMessage());
        }
        return revertRes;
    }

    private static String timeNow() {
        Date date = new Date();
        SimpleDateFormat FmDate = new SimpleDateFormat("HH:mm:ss");
        return FmDate.format(date);
    }
}
