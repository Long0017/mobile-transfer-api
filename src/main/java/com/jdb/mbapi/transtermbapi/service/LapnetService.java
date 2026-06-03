package com.jdb.mbapi.transtermbapi.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.jdb.mbapi.transtermbapi.domain.BankList;
import com.jdb.mbapi.transtermbapi.model.destInfo.DestInfo;
import com.jdb.mbapi.transtermbapi.model.lapnet.LapnetCreateTxn;
import com.jdb.mbapi.transtermbapi.model.req_res.AccNoReq;
import com.jdb.mbapi.transtermbapi.model.req_res.TxnReq;
import com.jdb.mbapi.transtermbapi.util.lapnet.*;
import io.micrometer.core.instrument.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class LapnetService {

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private BankListService bankListService;

    @Autowired
    LapnetUtil lapnetUtil;

    @Autowired
    SignatureUtil signUtil;

    @Autowired
    Gson gson;

    @Autowired
    ObjectMapper objectMapper;

    public DestInfo getOtherBank(AccNoReq accNoReq) {

        DestInfo destInfo = new DestInfo();

        try {

            // Check other bank open or not
            BankList bankInfo = bankListService.getBankByBankCode(accNoReq.getRequestId(), accNoReq.getDestBankCode());

            if (bankInfo == null){
                destInfo.setStatus(0);
                destInfo.setMessage("DISABLE TRANSFER TO DEST BANK");
            }
            else {
                // Set Date to lapnet
                OutgoingEnquiryRequest jsonReq = new OutgoingEnquiryRequest();
                jsonReq.setFrommember("JDB");
                jsonReq.setFromuser(accNoReq.getSourceCustNo());
                jsonReq.setFromaccount(accNoReq.getSourceAccountNo());
                jsonReq.setTomember(accNoReq.getDestBankCode());
                jsonReq.setToaccount(accNoReq.getDestAccountNo());
                jsonReq.setTotype("ACCOUNT");
                jsonReq.setReference(accNoReq.getExReferenceNo());
                jsonReq.setTime(dateTime());


                // TODO: Call Lapnet Service
                // Convert Format data
                ObjectMapper objectMapper = new ObjectMapper();
                String lapnetReq = objectMapper.writeValueAsString(jsonReq);

                ResponseEntity<OutgoingEnquiryResponse> resp = lapnetUtil.inquiry(lapnetReq);

                // TODO: When Lapnet Service Error Result Http Status
                if (resp.getStatusCode() != HttpStatus.OK) {
                    destInfo.setStatus(0);
                    destInfo.setMessage("DUPLICATED");
                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "Duplicated", "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");

                }
                // TODO: When Response Result From Lapnet Not OK
                else if (!resp.getBody().getResult().trim().equalsIgnoreCase("OK")) {
                    destInfo.setStatus(0);
                    destInfo.setMessage(resp.getBody().getResult());
                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", resp.getBody().getResult(), "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");
                }
                // TODO: Allow LAK Currency
                else if (!resp.getBody().getAccountccy().trim().equalsIgnoreCase("LAK")) {
                    destInfo.setStatus(0);
                    destInfo.setMessage("Destination currency not allow");

                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "Destination currency not allow", "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");
                } else {
                    // TODO: When No Error Exception
                    destInfo.setStatus(1);
                    destInfo.setMessage("SUCCESS");
                    destInfo.setAccountNo(accNoReq.getDestAccountNo());
                    destInfo.setAccountName(resp.getBody().getAccountname());
                    destInfo.setCurrency(resp.getBody().getAccountccy());
                    destInfo.setAccountType("");

                    // Log
                    loggingService.logInfo(accNoReq.getRequestId(), "GetOtherBank", "SUCCESS", "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");

                }
            }


        } catch (Exception e) {
            destInfo.setStatus(0);
            destInfo.setMessage("Lapnet Service Unavailable");
            e.printStackTrace();

            loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "service unavailable", "Request :" + accNoReq.toString() + ", error :" + e.getMessage(), "");
        }
        return destInfo;
    }

    public LapnetCreateTxn postLapNetCreateTxn(TxnReq txnReq) {
        LapnetCreateTxn lapnetCreateTxn = new LapnetCreateTxn();

        try {

            String purpose = txnReq.getDestBankCode().trim().toUpperCase() + " |" + txnReq.getDestAccountNo().trim() + " |" 
            + txnReq.getDestCurrency() + " |" + txnReq.getMemo();

            // Set Date to lapnet
            TransferOutPaymentRequest jsonReq = new TransferOutPaymentRequest();
            jsonReq.setFrommember("JDB");
            jsonReq.setFromuser(txnReq.getSourceCustNo());
            jsonReq.setFromaccount(txnReq.getSourceAccountNo());
            jsonReq.setTotype("ACCOUNT");
            jsonReq.setToaccount(txnReq.getDestAccountNo());
            jsonReq.setTomember(txnReq.getDestBankCode());
            jsonReq.setReference(txnReq.getExReferenceNo());
            jsonReq.setTime(dateTime());
            jsonReq.setAmount(txnReq.getTxnAmount());
            jsonReq.setCcy(txnReq.getSourceCurrency());
            jsonReq.setPurpose(txnReq.getMemo());
            jsonReq.setFee(txnReq.getFeeAmount());

            // TODO: Call Lapnet Service
            // Convert Format data
            ObjectMapper objectMapper = new ObjectMapper();
            String lapnetReq = objectMapper.writeValueAsString(jsonReq);

            ResponseEntity<String> resp = lapnetUtil.transfer(lapnetReq,jsonReq.getReference());

            TransferOutPaymentResponse transfer = objectMapper.readValue(resp.getBody(), TransferOutPaymentResponse.class);

            loggingService.logInfo(txnReq.getRequestId(), "TxnOtherBank", "DEBUG DATA INFO", "Request Lapnet :" + lapnetReq.toString() + ", Lapnet response :" + transfer.toString(), "");


            if (transfer.getResult().toUpperCase().equals("OK")) {
                lapnetCreateTxn.setStatus(true);
                lapnetCreateTxn.setMessage("SUCCESS");

            } else {

                if (StringUtils.isNotEmpty(transfer.getShouldrevert().toString()) && transfer.getShouldrevert().toString().trim().equals("1")) {
                    lapnetCreateTxn.setStatus(false);
                    lapnetCreateTxn.setShouldrevert(true);
                    lapnetCreateTxn.setMessage("REVERT");
                } else {
                    // get transaction
                    LapnetCreateTxn lapnetGetTxn = getCreatTxn(txnReq.getRequestId(), txnReq.getExReferenceNo());
                    lapnetCreateTxn.setStatus(lapnetGetTxn.getStatus());
                    lapnetCreateTxn.setShouldrevert(lapnetGetTxn.getShouldrevert());
                    lapnetCreateTxn.setMessage(lapnetGetTxn.getMessage());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            // get transaction
            LapnetCreateTxn lapnetGetTxnEx = getCreatTxn(txnReq.getRequestId(), txnReq.getExReferenceNo());

            lapnetCreateTxn.setStatus(lapnetGetTxnEx.getStatus());
            lapnetCreateTxn.setShouldrevert(lapnetGetTxnEx.getShouldrevert());
            lapnetCreateTxn.setMessage(lapnetGetTxnEx.getMessage());

            loggingService.logError(txnReq.getRequestId(), "TxnOtherBank", "SERVICE UNAVAILABLE, CREATE TRANSACTION  FAIL", "Request :" + txnReq.toString() + " , Error :" + e.getMessage(), "");
        }
        return lapnetCreateTxn;
    }

    private LapnetCreateTxn getCreatTxn(String requestId, String exReferenceNo){
        LapnetCreateTxn lapnetCreateTxn = new LapnetCreateTxn();
        String lapnetGetTxnReq = null;

        try {
            // get transaction if transaction fail
            GetTransactionReq getTransactionReq = new GetTransactionReq();
            getTransactionReq.setFrommember("JDB");
            getTransactionReq.setReference(exReferenceNo);
            ObjectMapper objectMapperGetTransaction = new ObjectMapper();
            lapnetGetTxnReq = objectMapperGetTransaction.writeValueAsString(getTransactionReq);

            ResponseEntity<?> getTxn = lapnetUtil.getTransaction(lapnetGetTxnReq,exReferenceNo);
            GetTransactionRes  getTransactionRes = this.signUtil.checkMapping(getTxn.getBody().toString(), GetTransactionRes.class);

            loggingService.logInfo(requestId, "GetTxnOtherBank", "DATA INFO", "Request Lapnet :" + lapnetGetTxnReq+ ", Lapnet response :" + getTxn, "");

            if (StringUtils.isNotEmpty(getTransactionRes.getTransferresponse().getShouldrevert().toString()) && getTransactionRes.getTransferresponse().getShouldrevert().toString().equals("1")){
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(true);
                lapnetCreateTxn.setMessage("REVERT");
            }else {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("TRANSACTION IS TAKING LONGER THEN USUAL, PLEASE CHECK BACK LATER.");
            }

        }catch (Exception e){
            lapnetCreateTxn.setStatus(false);
            lapnetCreateTxn.setShouldrevert(false);
            lapnetCreateTxn.setMessage("TRANSACTION IS TAKING LONGER THEN USUAL, PLEASE CHECK BACK LATER.");
            loggingService.logError(requestId, "GetTxnOtherBank", "SERVICE UNAVAILABLE, GET TRANSACTION  FAIL", "Request :" + lapnetGetTxnReq + " , Error :" + e.getMessage(), "");
        }
        return lapnetCreateTxn;
    }


    private static String dateTime() {
        Date date = new Date();
        SimpleDateFormat FmDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String result = FmDate.format(date);
        return result;
    }
}
