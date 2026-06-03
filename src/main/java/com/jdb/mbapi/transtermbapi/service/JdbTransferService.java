package com.jdb.mbapi.transtermbapi.service;

import com.jdb.mbapi.transtermbapi.model.req_res.TxnReq;
import com.jdb.mbapi.transtermbapi.util.fcubs.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class JdbTransferService {

    private static final String TXN_TYPE_P2P = "P2P";
    private static final String BANK_CODE_JDB = "JDB";
    private static final String SERVICE_UNAVAILABLE = "SERVICE UNAVAILABLE";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Value("${flexcube.params.tfr.body_prd}")
    private String tfrProductCode;

    @Value("${flexcube.params.tfr.chargecomp}")
    private String tfrFeeChargeComp;

    @Value("${flexcube.params.p2p.body_prd}")
    private String ptpProductCode;

    @Value("${flexcube.params.p2p.chargecomp}")
    private String ptpFeeChargeComp;

    @Value("${flexcube.params.lapnet.body_prd}")
    private String lapProductCode;

    @Value("${flexcube.params.lapnet.chargecomp}")
    private String lapFeeChargeComp;

    @Value("${flexcube.params.lapnet.gl_no}")
    private String lapGl;

    @Value("${flexcube.params.lapnet.gl_ccy}")
    private String lapGlCcy;

    @Value("${func_code}")
    private String funcCode;

    private final LoggingService loggingService;
    private final FcubsUtil fcubsUtil;

    public TransferRes jdbCreateTxn(String functionName, TxnReq txnReq) {
        TransferRes transferRes = new TransferRes();
        TransferReq transferReq = new TransferReq();

        try {
            populateTransferByTxnType(transferReq, txnReq);
            populateCommonFields(transferReq, txnReq);

            transferRes = fcubsUtil.callCreate(transferReq);

            loggingService.logDebug(txnReq.getRequestId(), functionName,
                    "Debug create transaction",
                    String.format("Request data: %s, Response data: %s", transferReq, transferRes), "");

        } catch (Exception e) {
            log.error("Create transaction failed for requestId: {}", txnReq.getRequestId(), e);
            transferRes.setStatus(false);
            transferRes.setMessage(SERVICE_UNAVAILABLE);
            loggingService.logError(txnReq.getRequestId(), functionName,
                    "SERVICE UNAVAILABLE, CREATE TRANSACTION FAIL",
                    String.format("Request data: %s, Error: %s", transferReq, e.getMessage()), "");
        }

        return transferRes;
    }

    public RevertRes revertTxn(String requestId, String functionName, RevertReq revertReq) {
        RevertRes revertRes = new RevertRes();

        try {
            revertReq.setFunctionCode(funcCode);

            revertRes = fcubsUtil.callReverse(revertReq);

            loggingService.logDebug(requestId, functionName,
                    "Debug revert transaction",
                    String.format("Request data: %s, Response data: %s", revertReq, revertRes), "");

            if (Boolean.TRUE.equals(revertRes.getStatus())) {
                loggingService.logInfo(requestId, functionName, "Revert Success",
                        String.format("Request data: %s, Response data: %s", revertReq, revertRes), "");
            } else {
                loggingService.logError(requestId, functionName, "Revert fail",
                        String.format("Request data: %s, Response data: %s", revertReq, revertRes), "");
            }

        } catch (Exception e) {
            log.error("Revert transaction failed for requestId: {}", requestId, e);
            revertRes.setStatus(false);
            revertRes.setMessage(SERVICE_UNAVAILABLE);
            loggingService.logError(requestId, functionName, SERVICE_UNAVAILABLE,
                    String.format("revertReq data: %s, Error: %s", revertReq, e.getMessage()), "");
        }

        return revertRes;
    }

    private void populateTransferByTxnType(TransferReq transferReq, TxnReq txnReq) {
        String txnType = txnReq.getTxnType().trim();

        if (TXN_TYPE_P2P.equals(txnType)) {
            configureP2PTransfer(transferReq, txnReq);
        } else if (BANK_CODE_JDB.equalsIgnoreCase(txnReq.getDestBankCode())) {
            configureInternalTransfer(transferReq, txnReq);
        } else {
            configureLapnetTransfer(transferReq, txnReq);
        }
    }

    private void configureP2PTransfer(TransferReq transferReq, TxnReq txnReq) {
        String narrative = String.format("Mobile P2P: From |%s |%s |To |%s |%s |%s |%s",
                txnReq.getSourceAccountNo(), txnReq.getSourceAccountName(),
                txnReq.getDestAccountNo(), txnReq.getDestAccountName(), txnReq.getMemo(),txnReq.getExReferenceNo());

        transferReq.setPrd(ptpProductCode);
        transferReq.setChgComp(ptpFeeChargeComp);
        transferReq.setOffsetAcc(txnReq.getDestAccountNo());
        transferReq.setNarrative(narrative);
    }

    private void configureInternalTransfer(TransferReq transferReq, TxnReq txnReq) {
        String narrative = String.format("Mobile Funds Transfer: From |%s |To |%s |%s |%s",
                txnReq.getSourceAccountName(), txnReq.getDestAccountName(), txnReq.getMemo(),txnReq.getExReferenceNo());

        transferReq.setPrd(tfrProductCode);
        transferReq.setChgComp(tfrFeeChargeComp);
        transferReq.setOffsetAcc(txnReq.getDestAccountNo());
        transferReq.setNarrative(narrative);
    }

    private void configureLapnetTransfer(TransferReq transferReq, TxnReq txnReq) {
        String narrative = String.format("LMPS TRANSFER |%s |%s |%s |%s |%s |%s |%s |%s",
                lapProductCode, txnReq.getDestBankCode(), txnReq.getDestAccountNo(),
                txnReq.getDestAccountName(), txnReq.getDestCurrency(), txnReq.getMemo(), timeNow(), txnReq.getExReferenceNo());

        transferReq.setPrd(lapProductCode);
        transferReq.setChgComp(lapFeeChargeComp);
        transferReq.setOffsetAcc(lapGl);
        transferReq.setOffsetCcy(lapGlCcy);
        transferReq.setNarrative(narrative);
        transferReq.setBillNo(txnReq.getDestAccountNo());
        transferReq.setBillName(txnReq.getDestAccountName());
    }

    private void populateCommonFields(TransferReq transferReq, TxnReq txnReq) {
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
    }

    private static String timeNow() {
        return LocalTime.now().format(TIME_FORMATTER);
    }
}
