package com.jdb.mbapi.transtermbapi.service.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdb.mbapi.transtermbapi.domain.BankList;
import com.jdb.mbapi.transtermbapi.model.destInfo.v1.DestInfoV1;
import com.jdb.mbapi.transtermbapi.model.lapnet.LapnetCreateTxn;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.AccNoReqV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.TxnReqV1;
import com.jdb.mbapi.transtermbapi.model.v2.Account.AccNoReqV2;
import com.jdb.mbapi.transtermbapi.model.v2.feeAndRate.FeesRateReq;
import com.jdb.mbapi.transtermbapi.model.v2.transfer.TxnReqV2;
import com.jdb.mbapi.transtermbapi.repository.v1.AccountListRepositoryV1;
import com.jdb.mbapi.transtermbapi.service.BankListService;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import com.jdb.mbapi.transtermbapi.service.noti.TelegramMessageService;
import com.jdb.mbapi.transtermbapi.util.lapnet.*;
import io.micrometer.core.instrument.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

@Service
@Slf4j
public class LapnetServiceV1 {
    @Value("${spring.profiles.active}")
    String profiles;

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private BankListService bankListService;

    @Autowired
    LapnetUtil lapnetUtil;

    @Autowired
    SignatureUtil signUtil;


    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    TelegramMessageService telegramMessageService;

    @Autowired
    AccountListRepositoryV1 accountListRepositoryV1;


    public DestInfoV1 getOtherBank(AccNoReqV1 accNoReq) {

        DestInfoV1 destInfo = new DestInfoV1();

        try {
            new BankList();
            BankList bankInfo = switch (accNoReq.getLanguage()) {
                case "LA" -> bankListService.getBankByBankCodeLA(accNoReq.getRequestId(), accNoReq.getDestBankCode());
                case "TH" -> bankListService.getBankByBankCodeTH(accNoReq.getRequestId(), accNoReq.getDestBankCode());
                case "CN" -> bankListService.getBankByBankCodeCN(accNoReq.getRequestId(), accNoReq.getDestBankCode());
                default -> bankListService.getBankByBankCode(accNoReq.getRequestId(), accNoReq.getDestBankCode());
            };
            // Check other bank open or not
            //System.out.println(accNoReq.getLanguage());

            //System.out.println(bankInfo);

            if (bankInfo == null) {
                destInfo.setStatus(0);
                destInfo.setMessage("DISABLE TRANSFER TO DEST BANK");
            } else {
                // Set Data to lapnet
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
                //log.info("lapnetReq; {}",lapnetReq);


                ResponseEntity<OutgoingEnquiryResponse> resp = lapnetUtil.inquiry(lapnetReq);

                loggingService.logDebug(accNoReq.getRequestId(), "GetOtherBank", "Get Other Bank Info", "Response", resp.getBody());


                //log.info("lapnet-inquiry-Res: {}",resp.getBody());

                //System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(resp.getBody()));

                // TODO: When Lapnet Service Error Result Http Status
                if (resp.getStatusCode() != HttpStatus.OK) {
                    destInfo.setStatus(0);
                    destInfo.setMessage("NO RESPONSE");
                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "NO RESPONSE",
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");

                }
                // TODO: When Response Result From Lapnet Not OK
                else if (!resp.getBody().getResult().trim().toUpperCase().equals("OK")) {
                    destInfo.setStatus(0);
                    destInfo.setMessage(resp.getBody().getResult());
                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", resp.getBody().getResult(),
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");
                }
                // TODO: Allow LAK Currency
//				else if (!resp.getBody().getAccountccy().trim().toUpperCase().equals("LAK")) {
//					destInfo.setStatus(0);
//					destInfo.setMessage("Destination currency not allow");
//
//					// Log
//					loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "Destination currency not allow",
//							"Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");
//				}
                else {
                    // TODO: When No Error Exception
                    destInfo.setStatus(1);
                    destInfo.setMessage("SUCCESS");
                    destInfo.setAccountNo(accNoReq.getDestAccountNo());
                    destInfo.setAccountName(resp.getBody().getAccountname());
                    destInfo.setCurrency(resp.getBody().getAccountccy());
                    destInfo.setAccountType("");
                    destInfo.setBankCode(bankInfo.getBankCode());
                    destInfo.setBankName(bankInfo.getBankFullName());
                    destInfo.setFeeList(resp.getBody().getFeelist());


                    // Log
                    loggingService.logInfo(accNoReq.getRequestId(), "GetOtherBank", "SUCCESS",
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");

                }
            }

        } catch (Exception e) {
            destInfo.setStatus(0);
            destInfo.setMessage("Lapnet Service Unavailable");
            e.printStackTrace();

            loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "service unavailable",
                    "Request :" + accNoReq.toString() + ", error :" + e.getMessage(), "");
        }
        return destInfo;
    }

    public DestInfoV1 getOtherBankV2(AccNoReqV2 accNoReq) {

        DestInfoV1 destInfo = new DestInfoV1();

        try {

            BankList bankInfo = switch (accNoReq.getLanguage()) {
                case "LA" ->
                        bankListService.getBankByBankCodeLA(accNoReq.getRequestId(), accNoReq.getDestination().getBankCode());
                case "TH" ->
                        bankListService.getBankByBankCodeTH(accNoReq.getRequestId(), accNoReq.getDestination().getBankCode());
                case "CN" ->
                        bankListService.getBankByBankCodeCN(accNoReq.getRequestId(), accNoReq.getDestination().getBankCode());
                default ->
                        bankListService.getBankByBankCode(accNoReq.getRequestId(), accNoReq.getDestination().getBankCode());
            };


            if (bankInfo == null) {
                destInfo.setStatus(0);
                destInfo.setMessage("DISABLE TRANSFER TO DEST BANK");
            } else {
                // Set Data to lapnet



                OutgoingEnquiryRequest jsonReq = new OutgoingEnquiryRequest();
                jsonReq.setFrommember("JDB");
                jsonReq.setFromuser(accNoReq.getSource().getCif());
                jsonReq.setFromaccount(accNoReq.getSource().getNumber());
                jsonReq.setTomember(accNoReq.getDestination().getBankCode());
                jsonReq.setToaccount(accNoReq.getDestination().getNumber());
                jsonReq.setTotype("ACCOUNT");
                jsonReq.setReference(accNoReq.getExternalReference());
                jsonReq.setTime(dateTime());
                String lapnetReq = objectMapper.writeValueAsString(jsonReq);




                loggingService.logDebug(accNoReq.getRequestId(), "GetOtherBank", "Get Other Bank Info", "Request", lapnetReq);
                ResponseEntity<OutgoingEnquiryResponse> resp = lapnetUtil.inquiry(lapnetReq);

                loggingService.logDebug(accNoReq.getRequestId(), "GetOtherBank", "Get Other Bank Info", "Response", resp.getBody());


                // TODO: When Lapnet Service Error Result Http Status
                if (resp.getStatusCode() != HttpStatus.OK) {
                    destInfo.setStatus(0);
                    destInfo.setMessage("NO RESPONSE");
                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "NO RESPONSE",
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");

                }
                // TODO: When Response Result From Lapnet Not OK
                else if (!resp.getBody().getResult().trim().equalsIgnoreCase("OK")) {
                    destInfo.setStatus(0);
                    destInfo.setMessage(resp.getBody().getResult());
                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", resp.getBody().getResult(),
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");
                } else {
                    // TODO: When No Error Exception
                    destInfo.setStatus(1);
                    destInfo.setMessage("SUCCESS");
                    destInfo.setAccountNo(accNoReq.getDestination().getNumber());
                    destInfo.setAccountName(resp.getBody().getAccountname());
                    destInfo.setCurrency(resp.getBody().getAccountccy());
                    destInfo.setAccountType("");
                    destInfo.setBankCode(bankInfo.getBankCode());
                    destInfo.setBankName(bankInfo.getBankFullName());
                    destInfo.setFeeList(resp.getBody().getFeelist());


                    // Log
                    loggingService.logInfo(accNoReq.getRequestId(), "GetOtherBank", "SUCCESS",
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");

                }
            }

        } catch (Exception e) {
            destInfo.setStatus(0);
            destInfo.setMessage("Lapnet Service Unavailable");
            e.printStackTrace();

            loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "service unavailable",
                    "Request :" + accNoReq.toString() + ", error :" + e.getMessage(), "");
        }
        return destInfo;
    }

    public DestInfoV1 getOtherBankFeeV2(FeesRateReq accNoReq) {

        DestInfoV1 destInfo = new DestInfoV1();

        try {

            BankList bankInfo = switch (accNoReq.getLanguage()) {
                case "LA" ->
                        bankListService.getBankByBankCodeLA(accNoReq.getRequestId(), accNoReq.getDestination().getBankCode());
                case "TH" ->
                        bankListService.getBankByBankCodeTH(accNoReq.getRequestId(), accNoReq.getDestination().getBankCode());
                case "CN" ->
                        bankListService.getBankByBankCodeCN(accNoReq.getRequestId(), accNoReq.getDestination().getBankCode());
                default ->
                        bankListService.getBankByBankCode(accNoReq.getRequestId(), accNoReq.getDestination().getBankCode());
            };
            // Check other bank open or not
            //System.out.println(accNoReq.getLanguage());

            //System.out.println(bankInfo);

            if (bankInfo == null) {
                destInfo.setStatus(0);
                destInfo.setMessage("DISABLE TRANSFER TO DEST BANK");
            } else {
                // Set Data to lapnet
                OutgoingEnquiryRequest jsonReq = new OutgoingEnquiryRequest();
                jsonReq.setFrommember("JDB");
                jsonReq.setFromuser(accNoReq.getSource().getCif());
                jsonReq.setFromaccount(accNoReq.getSource().getNumber());
                jsonReq.setTomember(accNoReq.getDestination().getBankCode());
                jsonReq.setToaccount(accNoReq.getDestination().getNumber());
                jsonReq.setTotype("ACCOUNT");
                jsonReq.setReference(accNoReq.getExternalReference());
                jsonReq.setTime(dateTime());

                // TODO: Call Lapnet Service
                // Convert Format data
                ObjectMapper objectMapper = new ObjectMapper();
                String lapnetReq = objectMapper.writeValueAsString(jsonReq);
                loggingService.logDebug(accNoReq.getRequestId(), "GetOtherBank", "Get Other Bank Info", "Request", lapnetReq);

                ResponseEntity<OutgoingEnquiryResponse> resp = lapnetUtil.inquiry(lapnetReq);

                loggingService.logDebug(accNoReq.getRequestId(), "GetOtherBank", "Get Other Bank Info", "Response", resp.getBody());


                log.info("lapnet-inquiry-Res: {}", objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(resp.getBody()));

                //System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(resp.getBody()));

                // TODO: When Lapnet Service Error Result Http Status
                if (resp.getStatusCode() != HttpStatus.OK) {
                    destInfo.setStatus(0);
                    destInfo.setMessage("NO RESPONSE");
                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "NO RESPONSE",
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");

                }
                // TODO: When Response Result From Lapnet Not OK
                else if (!resp.getBody().getResult().trim().equalsIgnoreCase("OK")) {
                    destInfo.setStatus(0);
                    destInfo.setMessage(resp.getBody().getResult());
                    // Log
                    loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", resp.getBody().getResult(),
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");
                }
                // TODO: Allow LAK Currency
//				else if (!resp.getBody().getAccountccy().trim().toUpperCase().equals("LAK")) {
//					destInfo.setStatus(0);
//					destInfo.setMessage("Destination currency not allow");
//
//					// Log
//					loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "Destination currency not allow",
//							"Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");
//				}
                else {
                    // TODO: When No Error Exception
                    destInfo.setStatus(1);
                    destInfo.setMessage("SUCCESS");
                    destInfo.setAccountNo(accNoReq.getDestination().getNumber());
                    destInfo.setAccountName(resp.getBody().getAccountname());
                    destInfo.setCurrency(resp.getBody().getAccountccy());
                    destInfo.setAccountType("");
                    destInfo.setBankCode(bankInfo.getBankCode());
                    destInfo.setBankName(bankInfo.getBankFullName());
                    destInfo.setFeeList(resp.getBody().getFeelist());


                    // Log
                    loggingService.logInfo(accNoReq.getRequestId(), "GetOtherBank", "SUCCESS",
                            "Request :" + accNoReq.toString() + ", Lapnet response :" + resp.getBody().toString(), "");

                }
            }

        } catch (Exception e) {
            destInfo.setStatus(0);
            destInfo.setMessage("Lapnet Service Unavailable");
            e.printStackTrace();

            loggingService.logError(accNoReq.getRequestId(), "GetOtherBank", "service unavailable",
                    "Request :" + accNoReq.toString() + ", error :" + e.getMessage(), "");
        }
        return destInfo;
    }

    public LapnetCreateTxn postLapNetCreateTxn(TxnReqV1 txnReq) {
        LapnetCreateTxn lapnetCreateTxn = new LapnetCreateTxn();

        try {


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

            String lapnetReq = objectMapper.writeValueAsString(jsonReq);


            ResponseEntity<String> resp = lapnetUtil.transfer(lapnetReq, jsonReq.getReference());

            //	log.info("resp: {}",resp.toString());

            //getCreatTxn(txnReq.getRequestId(), txnReq.getExReferenceNo());


            if (resp.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("GATEWAY_TIMEOUT");
                return lapnetCreateTxn;
            }

            if (resp.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("SERVICE_UNAVAILABLE");
                return lapnetCreateTxn;
            }
            if (resp.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("INTERNAL_SERVER_ERROR");
                return lapnetCreateTxn;
            }

            TransferOutPaymentResponse transfer = objectMapper.readValue(resp.getBody(), TransferOutPaymentResponse.class);

            loggingService.logDebug(jsonReq.getReference(), "lmpsTransfer", "Create Lapnet Transaction", "Response", transfer);


            if (transfer.getResult().equalsIgnoreCase("OK")) {
                lapnetCreateTxn.setStatus(true);
                lapnetCreateTxn.setMessage("SUCCESS");
                return lapnetCreateTxn;
            } else {

                // ------noti to telegram group
                try {

                    telegramMessageService.SendTelegramMessage(txnReq.getRequestId(),txnReq.getExReferenceNo(),"JDB",txnReq.getDestBankCode(), txnReq,transfer);

                } catch (Exception e) {
                    e.printStackTrace();
                }


                if (transfer.getShouldrevert() != null && transfer.getShouldrevert() == 1) {
                    lapnetCreateTxn.setStatus(false);
                    lapnetCreateTxn.setShouldrevert(true);
                    lapnetCreateTxn.setMessage("REVERT");
                    return lapnetCreateTxn;
                } else {
                    // get transaction
                    LapnetCreateTxn lapnetGetTxn = getCreatTxn(txnReq.getRequestId(), txnReq.getExReferenceNo());
                    lapnetCreateTxn.setStatus(lapnetGetTxn.getStatus());
                    lapnetCreateTxn.setShouldrevert(lapnetGetTxn.getShouldrevert());
                    lapnetCreateTxn.setMessage(lapnetGetTxn.getMessage());
                    return lapnetCreateTxn;
                }


            }

        } catch (Exception e) {
            e.printStackTrace();
            LapnetCreateTxn lapnetGetTxnEx = getCreatTxn(txnReq.getRequestId(), txnReq.getExReferenceNo());

            lapnetCreateTxn.setStatus(lapnetGetTxnEx.getStatus());
            lapnetCreateTxn.setShouldrevert(lapnetGetTxnEx.getShouldrevert());
            lapnetCreateTxn.setMessage(lapnetGetTxnEx.getMessage());


            loggingService.logError(txnReq.getRequestId(), "postLapNetCreateTxn", "SERVICE UNAVAILABLE",
                    "Error :" + e.getMessage(), lapnetGetTxnEx);

            return lapnetCreateTxn;
        }

    }

    public LapnetCreateTxn postLapNetCreateTxnV2(TxnReqV2 txnReq) {
        LapnetCreateTxn lapnetCreateTxn = new LapnetCreateTxn();

        try {


            // Set Date to lapnet
            TransferOutPaymentRequest jsonReq = new TransferOutPaymentRequest();
            jsonReq.setFrommember("JDB");
            jsonReq.setFromuser(txnReq.getSource().getCif());
            jsonReq.setFromaccount(txnReq.getSource().getNumber());
            jsonReq.setTotype("ACCOUNT");
            jsonReq.setToaccount(txnReq.getDestination().getNumber());
            jsonReq.setTomember(txnReq.getDestination().getBankCode());
            jsonReq.setReference(txnReq.getExternalReference());
            jsonReq.setTime(dateTime());
            jsonReq.setAmount(new BigDecimal(txnReq.getAmount().getAmount()));
            jsonReq.setCcy(txnReq.getSource().getCurrency());
            jsonReq.setPurpose(txnReq.getPurpose());
            jsonReq.setFee(new BigDecimal(txnReq.getFee().getAmount()));

            // TODO: Call Lapnet Service
            // Convert Format data

            String lapnetReq = objectMapper.writeValueAsString(jsonReq);
            ResponseEntity<String> resp = lapnetUtil.transfer(lapnetReq, jsonReq.getReference());

            //getCreatTxn(txnReq.getRequestId(), txnReq.getExReferenceNo());

            //  System.out.println(resp.getBody());


            if (resp.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("GATEWAY_TIMEOUT");
                return lapnetCreateTxn;
            }

            if (resp.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("SERVICE_UNAVAILABLE");
                return lapnetCreateTxn;
            }
            if (resp.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("INTERNAL_SERVER_ERROR");
                return lapnetCreateTxn;
            }

            TransferOutPaymentResponse transfer = objectMapper.readValue(resp.getBody(), TransferOutPaymentResponse.class);

            loggingService.logDebug(jsonReq.getReference(), "lmpsTransfer", "Create Lapnet Transaction", "Response", transfer);


            if (transfer.getResult().equalsIgnoreCase("OK")) {
                lapnetCreateTxn.setStatus(true);
                lapnetCreateTxn.setMessage("SUCCESS");
                return lapnetCreateTxn;
            } else {

                // ------noti to telegram group
                try {
                    String message = "LMPS TRANSACTION: " + new SimpleDateFormat("YYYY-MM-dd HH:mm:ss").format(new Date()) + ", (" + profiles + ")\n"
                            + "service: TRANSFER(JDB->" + txnReq.getDestination().getBankCode() + "),\n"
                            + "requestId: " + txnReq.getRequestId() + ",\n"
                            + "exReferenceNo: " + txnReq.getExternalReference() + ",\n"
                            + "transferRes: " + transfer;
                    telegramMessageService.SendTelegramMessage(txnReq.getRequestId(),txnReq.getExternalReference(),txnReq.getSource().getBankCode(),txnReq.getDestination().getBankCode(), txnReq,transfer);

                } catch (Exception e) {
                    e.printStackTrace();
                }


                if (transfer.getShouldrevert() != null && transfer.getShouldrevert() == 1) {
                    lapnetCreateTxn.setStatus(false);
                    lapnetCreateTxn.setShouldrevert(true);
                    lapnetCreateTxn.setMessage("REVERT");
                    return lapnetCreateTxn;
                } else {
                    // get transaction
                    LapnetCreateTxn lapnetGetTxn = getCreatTxn(txnReq.getRequestId(), txnReq.getExternalReference());
                    lapnetCreateTxn.setStatus(lapnetGetTxn.getStatus());
                    lapnetCreateTxn.setShouldrevert(lapnetGetTxn.getShouldrevert());
                    lapnetCreateTxn.setMessage(lapnetGetTxn.getMessage());
                    return lapnetCreateTxn;
                }


            }

        } catch (Exception e) {
            e.printStackTrace();
            LapnetCreateTxn lapnetGetTxnEx = getCreatTxn(txnReq.getRequestId(), txnReq.getExternalReference());

            lapnetCreateTxn.setStatus(lapnetGetTxnEx.getStatus());
            lapnetCreateTxn.setShouldrevert(lapnetGetTxnEx.getShouldrevert());
            lapnetCreateTxn.setMessage(lapnetGetTxnEx.getMessage());


            loggingService.logError(txnReq.getRequestId(), "postLapNetCreateTxn", "SERVICE UNAVAILABLE",
                    "Error :" + e.getMessage(), lapnetGetTxnEx);

            return lapnetCreateTxn;
        }

    }

    private LapnetCreateTxn getCreatTxn(String requestId, String exReferenceNo) {
        LapnetCreateTxn lapnetCreateTxn = new LapnetCreateTxn();
        String lapnetGetTxnReq = null;

        try {
            // get transaction if transaction fail
            GetTransactionReq getTransactionReq = new GetTransactionReq();
            getTransactionReq.setFrommember("JDB");
            getTransactionReq.setReference(exReferenceNo);

            lapnetGetTxnReq = objectMapper.writeValueAsString(getTransactionReq);

            log.info("getTransactionReq: {}", lapnetGetTxnReq);

            ResponseEntity<?> getTxn = lapnetUtil.getTransaction(lapnetGetTxnReq, exReferenceNo);

            log.info("getTransactionRes: {}", getTxn.getBody());

            if (getTxn.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("GATEWAY_TIMEOUT");
                return lapnetCreateTxn;
            }


            GetTransactionRes getTransactionRes = this.signUtil.checkMapping(getTxn.getBody().toString(),
                    GetTransactionRes.class);

            if (Objects.isNull(getTransactionRes.getTransferrequest()) || getTransactionRes.getTransferrequest() == null) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(true);
                lapnetCreateTxn.setMessage("REVERT");
                return lapnetCreateTxn;
            }


            if (Objects.nonNull(getTransactionRes.getTransferresponse()) && StringUtils.isNotEmpty(getTransactionRes.getTransferresponse().getShouldrevert().toString())
                    && getTransactionRes.getTransferresponse().getShouldrevert().toString().equals("1")) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(true);
                lapnetCreateTxn.setMessage(getTransactionRes.getTransferresponse().getResult());
                return lapnetCreateTxn;
            } else {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage("TRANSACTION IS TAKING LONGER THEN USUAL, PLEASE CHECK BACK LATER.");
                return lapnetCreateTxn;
            }

        } catch (Exception e) {
            e.printStackTrace();
            lapnetCreateTxn.setStatus(false);
            lapnetCreateTxn.setShouldrevert(false);
            lapnetCreateTxn.setMessage("TRANSACTION IS TAKING LONGER THEN USUAL, PLEASE CHECK BACK LATER. " + e.getMessage());
            loggingService.logError(requestId, "GetTxnOtherBank", "SERVICE UNAVAILABLE, GET TRANSACTION  FAIL",
                    "Response Error :" + e.getMessage(), "");
            return lapnetCreateTxn;
        }

    }

    private String dateTime() {
        Date date = new Date();
        SimpleDateFormat FmDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return FmDate.format(date);
    }
}
