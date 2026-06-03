package com.jdb.mbapi.transtermbapi.controller.v2;

import com.jdb.mbapi.transtermbapi.cach.CheckTransferRequest;
import com.jdb.mbapi.transtermbapi.cach.TransferCachService;
import com.jdb.mbapi.transtermbapi.controller.Response;
import com.jdb.mbapi.transtermbapi.domain.BankList;
import com.jdb.mbapi.transtermbapi.model.destInfo.v1.DestInfoV1;
import com.jdb.mbapi.transtermbapi.model.destInfo.v2.DestInfoV2;
import com.jdb.mbapi.transtermbapi.model.lapnet.LapnetCreateTxn;
import com.jdb.mbapi.transtermbapi.model.v2.Account.AccNoReqV2;
import com.jdb.mbapi.transtermbapi.model.v2.Account.DestinationAccReq;
import com.jdb.mbapi.transtermbapi.model.v2.Account.SourceReq;
import com.jdb.mbapi.transtermbapi.model.v2.transfer.*;
import com.jdb.mbapi.transtermbapi.repository.CheckDestRepositoryV2;
import com.jdb.mbapi.transtermbapi.service.BankListService;
import com.jdb.mbapi.transtermbapi.service.ISO.LapnetServiceISO;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import com.jdb.mbapi.transtermbapi.service.SecurityService;
import com.jdb.mbapi.transtermbapi.service.TopupTDService;
import com.jdb.mbapi.transtermbapi.service.noti.TelegramMessageService;
import com.jdb.mbapi.transtermbapi.service.v1.JdbTransferServiceV1;
import com.jdb.mbapi.transtermbapi.util.fcubs.RevertReq;
import com.jdb.mbapi.transtermbapi.util.fcubs.TransferRes;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyRes;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@CrossOrigin(origins = "*")
@RestController
@Validated
@RequestMapping("/v2")
@RequiredArgsConstructor
public class TransferControllerV2 {

    @Value("${flexcube.params.tfr.body_prd}")
    private String tfrProductCode;
    @Value("${allowCurrency}")
    private List<String> allowCurrency;
    @Value("${tdTopup.accountClass}")
    private List<String> tdTopupAccountClass;
    @Value("${tdTopup.allowCurrency}")
    private List<String> tdCurrency;

    private final SecurityService securityService;
    private final LoggingService loggingService;
    private final Response response;
    private final JdbTransferServiceV1 jdbTransferService;
    private final CheckDestRepositoryV2 checkDestRepository;
    private final LapnetServiceISO lapnetService;
    private final BankListService bankListService;
    private final TransferCachService transferCachService;
    private final TelegramMessageService telegramMessageService;
    private final TopupTDService topupTDService;

    private static final String transferFunc = "Transfer";

    @PostMapping("/transfer")
    public Object createTransaction(@Valid @RequestBody TxnReqV2 body) throws Exception {
        loggingService.logDebug(body.getRequestId(), transferFunc, "transfer", "Request", body);

        SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), transferFunc, body);
        if (!secVerifyRes.getSuccess()){
            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, secVerifyRes.getMessages(), "UNAUTHORIZED");
        }


        CheckTransferRequest chkTrnReq = transferCachService.FindInfoByRequestId(body.getRequestId());
        if (Objects.nonNull(chkTrnReq)) {
            loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.BAD_REQUEST.value()), "Duplicated request id", body.toString());
            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.CONFLICT, transferFunc, "Duplicated Request Id", "ALREADY_EXISTS");
        }

        transferCachService.SaveTransferRequest(getCheckTransferRequest(body));
        TxnResV2 txnRes = new TxnResV2();
        Tx tx = new Tx();
        TransferRes transferRes ;
        BankList bankList = switch (body.getLanguage()) {
            case "LA" -> bankListService.getBankByBankCodeLA(body.getRequestId(), body.getDestination().getBankCode());
            case "TH" -> bankListService.getBankByBankCodeTH(body.getRequestId(), body.getDestination().getBankCode());
            case "CN" -> bankListService.getBankByBankCodeCN(body.getRequestId(), body.getDestination().getBankCode());
            case "RU" -> bankListService.getBankByBankCodeRU(body.getRequestId(), body.getDestination().getBankCode());
            default -> bankListService.getBankByBankCode(body.getRequestId(), body.getDestination().getBankCode());
        };

        if (body.getDestination().getBankCode().equals("JDB")) {
            DestInfoV2 destInfo;
            try {
                destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSource().getCurrency(), body.getSource().getNumber(),
                        body.getDestination().getNumber(), body.getDestination().getCurrency(), body.getLanguage(), tfrProductCode, body.getSource().getCif());
                if (destInfo.getStatus() < 1) {
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc,
                            destInfo.getMessage(), "FAILED_PRECONDITION");
                }
            } catch (Exception e) {
                e.printStackTrace();
                return logAndError(body, e, HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", "UNAVAILABLE");
            }

            try {
                if (!tdTopupAccountClass.contains(destInfo.getAccountClass())) {
                    transferRes = jdbTransferService.jdbCreateTxnV2(transferFunc, body);
                } else {
                    if (!tdCurrency.contains(body.getSource().getCurrency())) {
                        return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, "Source currency not allow", "FAILED_PRECONDITION");
                    }
                    transferRes = topupTDService.callCreateTDTopup(body.getRequestId(), destInfo.getDestBranch(), destInfo.getAccountNo(), destInfo.getCurrency(), body.getAmount().getAmount(), destInfo.getSourceBranch(), body.getSource().getNumber(), body.getSource().getCurrency());
                    this.topupTDService.recordTopUpTD(transferRes, body);
                }
                if (!transferRes.getStatus()) {
                    sendTelegramIfNeeded(body, transferRes);
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc,
                            transferRes.getMessage(), "FAILED_PRECONDITION");
                }
            } catch (Exception e) {
                e.printStackTrace();
                return logAndError(body, e, HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", "UNAVAILABLE");
            }

            txnRes.setTx(buildTxnResV2(tx, transferRes, body, bankList, true));

        } else {

            if (!allowCurrency.contains(body.getSource().getCurrency())) {
                return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, "Source currency not allow", "FAILED_PRECONDITION");
            }

            try {
                AccNoReqV2 accNoReq = setAccNoReqV2(body);
                DestInfoV1 destInfoLapnet = lapnetService.inquiry(accNoReq);
                if (destInfoLapnet.getStatus().equals(0) || destInfoLapnet.getStatus().toString().equals("0")) {
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, destInfoLapnet.getMessage(), "FAILED_PRECONDITION");
                }
            } catch (Exception e) {
                e.printStackTrace();
                return logAndError(body, e, HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", "UNAVAILABLE");
            }

            try {
                transferRes = jdbTransferService.jdbCreateTxnV2(transferFunc, body);
                if (!transferRes.getStatus()) {
                    sendTelegramIfNeeded(body, transferRes);
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, transferRes.getMessage(), "FAILED_PRECONDITION");
                }
            } catch (Exception e) {
                e.printStackTrace();
                return logAndError(body, e, HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", "UNAVAILABLE");
            }


            try {
                LapnetCreateTxn lapnetCreateTxn = lapnetService.postLapNetCreateTxnV2(body, transferRes);
                if (!lapnetCreateTxn.getStatus()) {
                    loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.BAD_REQUEST.value()), lapnetCreateTxn.getMessage(), lapnetCreateTxn.toString());
                    if (lapnetCreateTxn.getShouldrevert()) {
                        RevertReq revertReq = new RevertReq();
                        revertReq.setExtRefNo(transferRes.getExtRefNo());
                        revertReq.setTrnRefNo(transferRes.getTrnRefNo());
                        revertReq.setRequestId(body.getRequestId());
                        revertReq.setBillNo("");
                        revertReq.setRemark("");
                        revertReq.setCompanyId(body.getDestination().getBankCode());
                        jdbTransferService.revertTxn(body.getRequestId(), transferFunc, revertReq);
                        return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, "Error and Reverse Money", "FAILED_PRECONDITION");
                    } else {
                        loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.BAD_REQUEST.value()), lapnetCreateTxn.toString(), lapnetCreateTxn.toString());
                        return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, "Destination Error", "FAILED_PRECONDITION");
                    }
                }

                txnRes.setTx(buildTxnResV2(tx, transferRes, body, bankList, false));

            } catch (Exception e) {
                e.printStackTrace();
                return logAndError(body, e, HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", "UNAVAILABLE");
            }
        }
        loggingService.logDebug(body.getRequestId(), transferFunc, "Transfer Response", "Response", txnRes);

        return txnRes;
    }

    private void sendTelegramIfNeeded(TxnReqV2 body, TransferRes transferRes) {
        if (!"Error in posting Accounting Entries".equals(transferRes.getMessage())) {
            try {
                telegramMessageService.SendTelegramMessage(body.getRequestId(), body.getExternalReference(), body.getSource().getBankCode(), body.getDestination().getBankCode(), body, transferRes);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private Object logAndError(TxnReqV2 body, Exception e, HttpStatus status, String msg, String code) {
        loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(status.value()), e.getMessage(), e.getMessage());
        return response.buildErrorResponseEntityV2(body.getRequestId(), status, transferFunc, msg, code);
    }

    private Tx buildTxnResV2(Tx tx, TransferRes transferRes, TxnReqV2 body, BankList bankList, boolean isJdb) {
        SourceRes source = new SourceRes();
        if (isJdb) {
            source.setCif(body.getSource().getCif());
            source.setNumber(transferRes.getTxnAcc());
            source.setDisplayName(body.getSource().getDisplayName());
        } else {
            source.setCif(transferRes.getTxnCustNo());
            source.setNumber(transferRes.getTxnAcc());
            source.setDisplayName(transferRes.getTxnAccName());
        }
        source.setCurrency(transferRes.getTxnCcy());
        source.setBankName(body.getSource().getBankName());
        source.setBankCode(body.getSource().getBankCode());

        DestinationRes destination = new DestinationRes();
        destination.setCif(body.getDestination().getCif());
        if (isJdb) {
            destination.setNumber(transferRes.getOffsetAcc());
            destination.setDisplayName(transferRes.getOffsetAccName());
            destination.setCurrency(transferRes.getOffsetCcy());
        } else {
            destination.setNumber(body.getDestination().getNumber());
            destination.setDisplayName(body.getDestination().getDisplayName());
            destination.setCurrency(body.getDestination().getCurrency());
        }
        destination.setBankName(bankList.getBankFullName());
        destination.setBankCode(body.getDestination().getBankCode());

        AmountRes amount = new AmountRes();
        amount.setAmount(String.valueOf(transferRes.getTxnAmt()));
        amount.setCurrency(transferRes.getTxnCcy());

        FeeRes fee = new FeeRes();
        fee.setAmount(String.valueOf(transferRes.getChgAmt()));
        fee.setCurrency(body.getFee().getCurrency());

        LcyAmountRes lcyAmount = new LcyAmountRes();
        lcyAmount.setAmount(String.valueOf(transferRes.getLcyAmt()));
        lcyAmount.setCurrency("LAK");

        LcyFeeRes lcyFee = new LcyFeeRes();
        lcyFee.setAmount(String.valueOf(transferRes.getLcyChgAmt()));
        lcyFee.setCurrency("LAK");

        tx.setReferenceNumber(transferRes.getTrnRefNo());
        tx.setExternalReference(body.getExternalReference());
        tx.setType(body.getType());
        tx.setSource(source);
        tx.setDestination(destination);
        tx.setAmount(amount);
        tx.setFee(fee);
        tx.setLcyAmount(lcyAmount);
        tx.setLcyFee(lcyFee);
        tx.setPurpose(body.getPurpose());
        tx.setTime(transferRes.getMakerStamp());
        return tx;
    }

    private static AccNoReqV2 setAccNoReqV2(TxnReqV2 body) {
        AccNoReqV2 accNoReq = new AccNoReqV2();
        accNoReq.setRequestId(body.getRequestId());
        accNoReq.setType(body.getType());
        accNoReq.setExternalReference(body.getExternalReference());
        accNoReq.setSource(new SourceReq(body.getSource().getCif(), body.getSource().getNumber(), body.getSource().getCurrency()));
        accNoReq.setDestination(new DestinationAccReq(body.getDestination().getNumber(), body.getDestination().getBankCode()));
        accNoReq.setLanguage(body.getLanguage().trim());
        return accNoReq;
    }

    private static CheckTransferRequest getCheckTransferRequest(TxnReqV2 body) {
        CheckTransferRequest q = new CheckTransferRequest();
        q.setRequestId(body.getRequestId());
        q.setTxnType(body.getType());
        q.setSourceCustNo(body.getSource().getCif());
        q.setSourceAccountNo(body.getSource().getNumber());
        q.setSourceAccountName(body.getSource().getDisplayName());
        q.setSourceCurrency(body.getSource().getCurrency());
        q.setExReferenceNo(body.getExternalReference());
        q.setDestBankCode(body.getDestination().getBankCode());
        q.setDestCustNo(body.getDestination().getCif());
        q.setDestAccountNo(body.getDestination().getNumber());
        q.setDestAccountName(body.getDestination().getDisplayName());
        q.setDestCurrency(body.getDestination().getCurrency());
        q.setTxnAmount(new BigDecimal(body.getAmount().getAmount()));
        q.setFeeAmount(new BigDecimal(body.getFee().getAmount()));
        q.setMemo(body.getPurpose());
        q.setImgUrl(body.getImgUrl());
        return q;
    }
}
