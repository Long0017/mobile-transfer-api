package com.jdb.mbapi.transtermbapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdb.mbapi.transtermbapi.exception.InvalidInputException;
import com.jdb.mbapi.transtermbapi.exception.ServiceUnavailableException;
import com.jdb.mbapi.transtermbapi.exception.ServiceUnavailableHaveMsgException;
import com.jdb.mbapi.transtermbapi.exception.UnauthorizedException;
import com.jdb.mbapi.transtermbapi.model.destInfo.DestInfo;
import com.jdb.mbapi.transtermbapi.model.lapnet.LapnetCreateTxn;
import com.jdb.mbapi.transtermbapi.model.req_res.AccNoReq;
import com.jdb.mbapi.transtermbapi.model.req_res.TxnReq;
import com.jdb.mbapi.transtermbapi.model.req_res.TxnRes;
import com.jdb.mbapi.transtermbapi.repository.CheckDestRepository;
import com.jdb.mbapi.transtermbapi.service.*;
import com.jdb.mbapi.transtermbapi.util.fcubs.RevertReq;
import com.jdb.mbapi.transtermbapi.util.fcubs.RevertRes;
import com.jdb.mbapi.transtermbapi.util.fcubs.TransferRes;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyRes;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.util.ArrayList;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@Validated
public class TransferController {
    @Autowired
    ObjectMapper jsonMapper; //JSON Mapper

    @Autowired
    private SecurityService securityService;

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private Response response;

    @Autowired
    private JdbTransferService jdbTransferService;

    @Autowired
    private CheckDestRepository checkDestRepository;

    @Autowired
    LapnetService lapnetService;

    final String transferFunc="transfer";
    @PostMapping("/transfer")
    public ResponseEntity<?> createTransaction(@Valid @RequestBody TxnReq body) throws Exception {
        // verify token, signHash and data
        SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), transferFunc, body);
        // if verify fail
        if (!secVerifyRes.getSuccess())
            throw new UnauthorizedException(body.getRequestId(), transferFunc, secVerifyRes.getMessages(), "Data request : " + body + ", Error : " + secVerifyRes.getMessages());
        // end Security service verify data for request

        List<TxnRes> result = new ArrayList<>();
        TxnRes txnRes = new TxnRes();
        TransferRes transferRes = new TransferRes();

        // Create transaction on jdb
        if (body.getDestBankCode().equals("JDB") || body.getDestBankCode() == "JDB") {

            // check before policy transfer
            DestInfo destInfo = new DestInfo();
            try {
                destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSourceCurrency(), body.getDestAccountNo(), body.getDestCurrency());

                if (destInfo.getStatus().equals(0) || destInfo.getStatus().toString() == "0")
                    throw new InvalidInputException(body.getRequestId(), transferFunc, destInfo.getMessage(), "");
            }catch (InvalidInputException e) {
                throw new InvalidInputException(body.getRequestId(), transferFunc, e.getMessage(), "");
            } catch (Exception e) {
                throw new ServiceUnavailableException(body.getRequestId(), transferFunc, e.getMessage(), "");
            }

            try {
                transferRes = jdbTransferService.jdbCreateTxn(transferFunc, body);
                // Create transaction error
                if (!transferRes.getStatus()) throw new InvalidInputException(body.getRequestId(), transferFunc, transferRes.getMessage(), "");
            }catch (InvalidInputException e) {
                throw new InvalidInputException(body.getRequestId(), transferFunc, e.getMessage(), "");
            } catch (Exception e) {
                e.printStackTrace();
                throw new ServiceUnavailableException(body.getRequestId(), transferFunc, e.getMessage(), "");
            }

            // create transaction success
            txnRes.setExReferenceNo(transferRes.getExtRefNo());
            txnRes.setRefNo(transferRes.getTrnRefNo());
            txnRes.setSourceCustNo(transferRes.getTxnCustNo());
            txnRes.setSourceAccountNo(transferRes.getTxnAcc());
            txnRes.setSourceAccountName(transferRes.getTxnAccName());
            txnRes.setSourceCurrency(transferRes.getTxnCcy());
            txnRes.setDestBankCode(body.getDestBankCode());
            txnRes.setDestCustNo(body.getDestCustNo());
            txnRes.setDestAccountNo(transferRes.getOffsetAcc());
            txnRes.setDestAccountName(transferRes.getOffsetAccName());
            txnRes.setDestCurrency(transferRes.getOffsetCcy());
            txnRes.setTxnAmount(transferRes.getTxnAmt());
            txnRes.setTxnLcyAmount(transferRes.getLcyAmt());
            txnRes.setFeeAmount(transferRes.getChgAmt());
            txnRes.setFeeLcyAmount(transferRes.getLcyChgAmt());
            txnRes.setMemo(body.getMemo());
            txnRes.setImgUrl(body.getImgUrl());
            txnRes.setTxnDateTime(transferRes.getMakerStamp());
            result.add(txnRes);
        }
        // create transaction in labnet
        else {

            // check Source currency
            try{
                if (!body.getSourceCurrency().trim().toUpperCase().equals("LAK")){

                    throw new InvalidInputException(body.getRequestId(), transferFunc, "Source currency not allow", "");
                }
            }catch (InvalidInputException e){
                throw new InvalidInputException(body.getRequestId(), transferFunc, "Source currency not allow", "");
            }

            // call to check dest account info
            try{
                AccNoReq accNoReq = new AccNoReq();
                accNoReq.setRequestId(body.getRequestId());
                accNoReq.setTxnType(body.getTxnType());
                accNoReq.setSourceCustNo(body.getSourceCustNo());
                accNoReq.setSourceAccountNo(body.getSourceAccountNo());
                accNoReq.setSourceCurrency(body.getSourceCurrency());
                accNoReq.setDestBankCode(body.getDestBankCode());
                accNoReq.setDestAccountNo(body.getDestAccountNo());
                accNoReq.setExReferenceNo(body.getExReferenceNo());

                DestInfo destInfoLapnet = lapnetService.getOtherBank(accNoReq);

                    if (destInfoLapnet.getStatus().equals(0) || destInfoLapnet.getStatus().toString() == "0") throw new InvalidInputException(body.getRequestId(), transferFunc, destInfoLapnet.getMessage(), "Check account before transfer");

            }catch (Exception e){
                e.printStackTrace();
                throw new InvalidInputException(body.getRequestId(), transferFunc, e.getMessage(), "");
            }

            // core banking create transaction
            try {
                transferRes = jdbTransferService.jdbCreateTxn(transferFunc, body);

                // Create transaction error
                if (!transferRes.getStatus()) throw new  InvalidInputException(body.getRequestId(), transferFunc, transferRes.getMessage(), "");
            } catch (InvalidInputException e) {
                e.printStackTrace();
                throw new  InvalidInputException(body.getRequestId(), transferFunc, transferRes.getMessage(), "");
            }

            // create transaction on lapnet
            try{
                LapnetCreateTxn lapnetCreateTxn = lapnetService.postLapNetCreateTxn(body);

                // transfer Lapnet  fail
                if (!lapnetCreateTxn.getStatus()){
                    // and Shouldrevert = 1
                    if (lapnetCreateTxn.getShouldrevert()){
                        // revert transaction
                        RevertReq revertReq = new RevertReq();
                        revertReq.setExtRefNo(transferRes.getExtRefNo());
                        revertReq.setTrnRefNo(transferRes.getTrnRefNo());
                        revertReq.setRequestId(body.getRequestId());
                        revertReq.setBillNo("");
                        revertReq.setRemark("");
                        revertReq.setCompanyId(body.getDestBankCode());

                        RevertRes revertRes = jdbTransferService.revertTxn(body.getRequestId(), transferFunc, revertReq);
                        throw new ServiceUnavailableException(body.getRequestId(), transferFunc, lapnetCreateTxn.toString(), "");
                    }
                    // Not Revert
                    else {
                        throw new ServiceUnavailableHaveMsgException(body.getRequestId(), transferFunc, lapnetCreateTxn.toString(), "");
                    }
                }else {
                    // create transaction success
                    txnRes.setExReferenceNo(transferRes.getExtRefNo());
                    txnRes.setRefNo(transferRes.getTrnRefNo());
                    txnRes.setSourceCustNo(transferRes.getTxnCustNo());
                    txnRes.setSourceAccountNo(transferRes.getTxnAcc());
                    txnRes.setSourceAccountName(transferRes.getTxnAccName());
                    txnRes.setSourceCurrency(transferRes.getTxnCcy());
                    txnRes.setDestBankCode(body.getDestBankCode());
                    txnRes.setDestCustNo(body.getDestCustNo());
                    txnRes.setDestAccountNo(body.getDestAccountNo());
                    txnRes.setDestAccountName(body.getDestAccountName());
                    txnRes.setDestCurrency(body.getDestCurrency());
                    txnRes.setTxnAmount(transferRes.getTxnAmt());
                    txnRes.setTxnLcyAmount(transferRes.getLcyAmt());
                    txnRes.setFeeAmount(transferRes.getChgAmt());
                    txnRes.setFeeLcyAmount(transferRes.getLcyChgAmt());
                    txnRes.setMemo(body.getMemo());
                    txnRes.setImgUrl(body.getImgUrl());
                    txnRes.setTxnDateTime(transferRes.getMakerStamp());
                    result.add(txnRes);
                }

            }catch (ServiceUnavailableHaveMsgException e){
                e.printStackTrace();
                throw new ServiceUnavailableHaveMsgException(body.getRequestId(), transferFunc, e.getMessage(), "");
            }catch (Exception e){
                e.printStackTrace();
                throw new ServiceUnavailableException(body.getRequestId(), transferFunc, e.getMessage(), "");
            }
        }

        // final result
        return response.buildResponseEntity(transferFunc, body.getRequestId(), result);
    }
}
