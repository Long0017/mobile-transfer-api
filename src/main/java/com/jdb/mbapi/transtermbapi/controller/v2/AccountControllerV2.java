package com.jdb.mbapi.transtermbapi.controller.v2;

import com.jdb.mbapi.transtermbapi.controller.Response;
import com.jdb.mbapi.transtermbapi.domain.BankList;
import com.jdb.mbapi.transtermbapi.domain.v1.AccountListResponseResultV1;
import com.jdb.mbapi.transtermbapi.domain.v1.AccountListV1;
import com.jdb.mbapi.transtermbapi.domain.v1.TxnHistoryV1;
import com.jdb.mbapi.transtermbapi.exception.NotFoundException;
import com.jdb.mbapi.transtermbapi.exception.ServiceUnavailableException;
import com.jdb.mbapi.transtermbapi.exception.UnauthorizedException;
import com.jdb.mbapi.transtermbapi.model.accInfo.V1.SourceAccountInfoV1;
import com.jdb.mbapi.transtermbapi.model.destInfo.v1.DestInfoV1;
import com.jdb.mbapi.transtermbapi.model.destInfo.v2.DestInfoV2;
import com.jdb.mbapi.transtermbapi.model.lvi.Insurance;
import com.jdb.mbapi.transtermbapi.model.lvi.InsurancePaymentInfo;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.*;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax.GetLandTaxInfo;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax.PayAbleTaxDetail;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.school.GetSchoolList;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.school.GetSchoolPaymentHis;
import com.jdb.mbapi.transtermbapi.model.v2.Account.AccNoReqV2;
import com.jdb.mbapi.transtermbapi.model.v2.Account.AccNoResV2;
import com.jdb.mbapi.transtermbapi.model.v2.Account.DestinationAccRes;
import com.jdb.mbapi.transtermbapi.model.v2.Banklist.BankListV2Res;
import com.jdb.mbapi.transtermbapi.repository.CheckDestRepositoryV2;
import com.jdb.mbapi.transtermbapi.repository.insurance.InsurancePaymentInfoRepo;
import com.jdb.mbapi.transtermbapi.repository.v1.TxnHistoryRepositoryV1;
import com.jdb.mbapi.transtermbapi.repository.v1.landTax.GetLandDetailsRepo;
import com.jdb.mbapi.transtermbapi.repository.v1.landTax.GetLandTaxInfoRepo;
import com.jdb.mbapi.transtermbapi.service.ISO.LapnetServiceISO;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import com.jdb.mbapi.transtermbapi.service.SecurityService;
import com.jdb.mbapi.transtermbapi.service.v1.AccountListServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.BankListServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.FeeServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.GetDestNameServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.school.GetSchoolListService;
import com.jdb.mbapi.transtermbapi.service.v1.school.GetSchoolPaymentHisService;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyRes;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/v2/getInfo")
@Validated
@RequiredArgsConstructor
public class AccountControllerV2 {
    @Value("${flexcube.params.tfr.body_prd}")
    String tfrProductCode;
    @Value("${allowCurrency}")
    List<String> allowCurrency;


    private final SecurityService securityService;
    private final LoggingService loggingService;
    private final Response response;
    private final BankListServiceV1 bankListService;
    private final AccountListServiceV1 accountListService;
    private final CheckDestRepositoryV2 checkDestRepository;
    private final TxnHistoryRepositoryV1 txnHistoryRepository;
    private final FeeServiceV1 feeService;
    private final LapnetServiceISO lapnetService;
    private final GetDestNameServiceV1 destNameServiceV1;
    private final GetSchoolListService getSchoolListService;
    private final GetSchoolPaymentHisService getSchoolPaymentHisService;
    private final GetLandTaxInfoRepo getLandTaxInfoRepo;
    private final GetLandDetailsRepo getLandDetailsRepo;
    private final InsurancePaymentInfoRepo insurancePaymentInfoRepo;

    private static final String destAccount = "DestAccount";
    private static final String bankList = "BankList";
    private static final String destAccountP2p = "DestAccountP2P";
    private static final String verifyByRefNo = "VerifyByRefNo";

    @PostMapping("/bankList")
    public Object getBankList(@Valid @RequestBody BankListReqV1 body) throws Exception {
        // verify token, signHash and data
        SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), bankList, body);
        // if verify fail
        if (!secVerifyRes.getSuccess())
            throw new UnauthorizedException(body.getRequestId(), bankList, secVerifyRes.getMessages(),
                    "Data request : " + body + ", Error : " + secVerifyRes.getMessages());
        // end Security service verify data for request

        BankListV2Res responseNew = new BankListV2Res();
        List<BankList> result;

        try {

            result = switch (body.getLanguage()) {
                case "LA" -> bankListService.getBankListLA(body);
                case "TH" -> bankListService.getBankListTH(body);
                case "CN" -> bankListService.getBankListCN(body);
                case "RU" -> bankListService.getBankListRU(body);
                default -> bankListService.getBankList(body);
            };

            if (result.isEmpty()) {
                return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.NOT_FOUND, bankList,
                        "Data not found", "NOT_FOUND");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceUnavailableException(body.getRequestId(), bankList, "", e.getMessage());
        }

        // final result
        responseNew.setBankList(result);
//		return response.buildResponseEntityV2(body.getRequestId(),HttpStatus.OK,bankList,  result);
        loggingService.logDebug(body.getRequestId(), bankList, "BankList Response", "Response", responseNew);
        return responseNew;
    }


    @PostMapping("/destAccount")
    public Object getDestAccount(@Valid @RequestBody AccNoReqV2 body) throws Exception {

        loggingService.logDebug(body.getRequestId(), destAccount, "DestAccount", "Request", body);

        SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), destAccount, body);
        loggingService.logInfo(body.getRequestId(), destAccount, "SecVerifyRes", "Response", secVerifyRes);
        // if verify fail
        if (!secVerifyRes.getSuccess())
            throw new UnauthorizedException(body.getRequestId(), destAccount, secVerifyRes.getMessages(),
                    "Data request : " + body + ", Error : " + secVerifyRes.getMessages());

        //todo: Destination Account Info
        AccNoResV2 result = new AccNoResV2();
        List<DestinationAccRes> d = new ArrayList<>();

        List<AccountListV1> accountLists ;

        BankList bankList = new BankList();
        try {
            //todo: JDB Bank
            if (body.getDestination().getBankCode().equals("JDB")) {
                //todo: JDB bank P2P
                if (body.getType().equals("P2P")) {
                    try {
                        // destination account

                        accountLists = accountListService.getAccListByCustV2(destAccount, body);
                        loggingService.logInfo(body.getRequestId(), destAccount, "accountLists", "Response",
                                accountLists);
                        if (accountLists.isEmpty())
                            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Invalid Destination Account No", "FAILED_PRECONDITION");
                        for (AccountListV1 accountList : accountLists) {


                            if (body.getLanguage().equals("EN")) {
                                bankList = bankListService.getBankByBankCode(body.getRequestId(),
                                        body.getDestination().getBankCode());
                            }
                            if (body.getLanguage().equals("LA")) {
                                bankList = bankListService.getBankByBankCodeLA(body.getRequestId(),
                                        body.getDestination().getBankCode());
                            }
                            if (body.getLanguage().equals("TH")) {
                                bankList = bankListService.getBankByBankCodeTH(body.getRequestId(),
                                        body.getDestination().getBankCode());
                            }
                            if (body.getLanguage().equals("CN")) {
                                bankList = bankListService.getBankByBankCodeCN(body.getRequestId(),
                                        body.getDestination().getBankCode());
                            }
                            if (body.getLanguage().equals("RU")) {
                                bankList = bankListService.getBankByBankCodeRU(body.getRequestId(),
                                        body.getDestination().getBankCode());
                            }
                            loggingService.logInfo(body.getRequestId(), destAccount, "destAccount", "Response", bankList);
                            DestinationAccRes dr = new DestinationAccRes();
                            dr.setCif(accountList.getCustNo());
                            dr.setNumber(accountList.getAccountNo());
                            dr.setDisplayName(accountList.getAccountName());
                            dr.setType(accountList.getAccountType());
                            dr.setCurrency(accountList.getCurrency());
                            dr.setBankCode(bankList.getBankCode());
                            dr.setBankName(bankList.getBankFullName());
                            d.add(dr);

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        loggingService.logResError(body.getRequestId(), destAccount, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());
                        return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.SERVICE_UNAVAILABLE, destAccount, "Service Unavailable", "UNAVAILABLE");
                    }

                }
                //todo: JDB bank TRANSFER
                else if (body.getType().equals("TRF")) {
                    DestInfoV2 destInfo;
                    try {
                        destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSource().getCurrency(), body.getSource().getNumber(), body.getDestination().getNumber(), "0", body.getLanguage(), tfrProductCode, body.getSource().getCif());
                        loggingService.logInfo(body.getRequestId(), destAccount, "destInfo", "Response", destInfo);
                        if (destInfo.getStatus() < 1) {
                            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, destInfo.getMessage(), "FAILED_PRECONDITION");
                        }

                        DestinationAccRes dr = new DestinationAccRes();
                        dr.setCif(destInfo.getCustNo());
                        dr.setNumber(destInfo.getAccountNo());
                        dr.setDisplayName(destInfo.getAccountName());
                        dr.setType(destInfo.getAccountType());
                        dr.setCurrency(destInfo.getCurrency());
                        dr.setBankCode(destInfo.getBankCode());
                        dr.setBankName(destInfo.getBankName());

                        d.add(dr);

                    } catch (Exception e) {
                        e.printStackTrace();
                        loggingService.logResError(body.getRequestId(), destAccount, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());
                        return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.SERVICE_UNAVAILABLE, destAccount, "Service Unavailable", "UNAVAILABLE");
                    }
                }
                //todo: Invalid transfer type
                else {
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Invalid Transaction type", "FAILED_PRECONDITION");
                }
            }
            //todo: Other bank transfer via LMPS(LAPNET)
            else {
                DestInfoV1 destInfoLapnet ;
                if (body.getType().equals("TRF")) {
                    try {

                        if (!allowCurrency.contains(body.getSource().getCurrency())) {
                            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Source currency not allow", "FAILED_PRECONDITION");
                        }

                        BankList bankInfo = switch (body.getLanguage()) {
                            case "LA" ->
                                    bankListService.getBankByBankCodeLA(body.getRequestId(), body.getDestination().getBankCode());
                            case "TH" ->
                                    bankListService.getBankByBankCodeTH(body.getRequestId(), body.getDestination().getBankCode());
                            case "CN" ->
                                    bankListService.getBankByBankCodeCN(body.getRequestId(), body.getDestination().getBankCode());
                            default ->
                                    bankListService.getBankByBankCode(body.getRequestId(), body.getDestination().getBankCode());
                        };
                        if(bankInfo==null){
                            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Invalid Destination Bank", "FAILED_PRECONDITION");
                        }

                        destInfoLapnet = lapnetService.inquiry(body);

                        loggingService.logDebug(body.getRequestId(), destAccount, "lmps inquiry", "Response", destInfoLapnet);

                        if (destInfoLapnet.getStatus().equals(0) || destInfoLapnet.getStatus().toString().equals("0")) {
                            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, destInfoLapnet.getMessage(), "FAILED_PRECONDITION");
                        }

                        if (!destInfoLapnet.getCurrency().contains(body.getSource().getCurrency())) {
                            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Source currency not allow", "FAILED_PRECONDITION");
                        }

                        DestinationAccRes dr = new DestinationAccRes();
                        dr.setCif(destInfoLapnet.getAccountNo());
                        dr.setNumber(destInfoLapnet.getAccountNo());
                        dr.setDisplayName(destInfoLapnet.getAccountName());
                        dr.setType(destInfoLapnet.getAccountType());
                        dr.setCurrency(destInfoLapnet.getCurrency());
                        dr.setBankCode(bankInfo.getBankCode());
                        dr.setBankName(bankInfo.getBankFullName());

                        d.add(dr);

                    } catch (Exception e) {
                        e.printStackTrace();
                        loggingService.logResError(body.getRequestId(), destAccount, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());
                        return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.SERVICE_UNAVAILABLE, destAccount, "Service Unavailable", "UNAVAILABLE");
                    }
                } else {
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount,
                            "Invalid Transaction type", "FAILED_PRECONDITION");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            loggingService.logResError(body.getRequestId(), destAccount, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());
            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.SERVICE_UNAVAILABLE, destAccount, "Service Unavailable", "UNAVAILABLE");
        }

        result.setDestinations(d);

        loggingService.logDebug(body.getRequestId(), destAccount, "DestAccount Response", "Response", result);
        return result;
    }


    @PostMapping("/destAccountP2p")
    public Object getDestAccountP2p(@Valid @RequestBody AccNoReqV1 body) throws Exception {
        //log.info(body.toString());
        // verify token, signHash and data
        SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), destAccountP2p, body);
        // if verify fail
        if (!secVerifyRes.getSuccess())
            throw new UnauthorizedException(body.getRequestId(), destAccountP2p, secVerifyRes.getMessages(),
                    "Data request : " + body + ", Error : " + secVerifyRes.getMessages());
        // end Security service verify data for request
        // Destination Account Info


        AccNoResV2 result = new AccNoResV2();
        List<DestinationAccRes> d = new ArrayList<>();


        // AccountListV1 accountList = new AccountListV1();
        AccountListResponseResultV1 accountList = new AccountListResponseResultV1();
        // set for default get rate
        accountList.setCurrency("0");
        List<AccountListV1> accountLists = new ArrayList<AccountListV1>();
        List<AccountListResponseResultV1> account_Lists = new ArrayList<AccountListResponseResultV1>();

        // Source Account Info
        List<SourceAccountInfoV1> sourceAccountInfos = new ArrayList<>();
        SourceAccountInfoV1 sourceAccountInfo = new SourceAccountInfoV1();

        try {
            if (body.getDestBankCode().equals("JDB")) {
                // JDB bank P2P
                if (body.getTxnType().equals("P2P")) {
                    DestInfoV2 destInfo = new DestInfoV2();
                    try {

                        destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSourceCurrency(), body.getSourceAccountNo(),
                                body.getDestAccountNo(), "0", body.getLanguage(), tfrProductCode, body.getSourceCustNo());
                        //log.info(destInfo.toString());
                        loggingService.logInfo(body.getRequestId(), destAccountP2p, "destInfo", "Response", destInfo);

                        if (destInfo.getStatus().equals(0) || destInfo.getStatus().toString().equals("0")) {
                            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST,
                                    destAccountP2p, destInfo.getMessage(), "FAILED_PRECONDITION");
                        }

                        // get data

                        DestinationAccRes dr = new DestinationAccRes();
                        dr.setCif(destInfo.getCustNo());
                        dr.setNumber(destInfo.getAccountNo());
                        dr.setDisplayName(destInfo.getAccountName());
                        dr.setType(destInfo.getAccountType());
                        dr.setCurrency(destInfo.getCurrency());
                        dr.setBankCode(destInfo.getBankCode());
                        dr.setBankName(destInfo.getBankName());
                        d.add(dr);

                    } catch (Exception e) {
                        e.printStackTrace();
                        throw new ServiceUnavailableException(body.getRequestId(), destAccount, "Service Unavailable",
                                e.getMessage());
                    }
                }
                // Not support
                else {
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST,
                            destAccountP2p, "Invalid Transaction type", "FAILED_PRECONDITION");
                }
            } else {

                return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccountP2p,
                        "Invalid Bank Code", "FAILED_PRECONDITION");
            }


        } catch (NotFoundException e) {
            e.printStackTrace();
            throw new ServiceUnavailableException(body.getRequestId(), destAccountP2p, "Service Unavailable",
                    e.getMessage());
        }

        result.setDestinations(d);
        loggingService.logDebug(body.getRequestId(), destAccount, "DestAccount P2P Response", "Response", result);
        return result;
    }


    @PostMapping("/verifyByRefNo")
    public Object verifyByRefNo(@Valid @RequestBody TxnHisReqV1 body) throws Exception {

        SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), verifyByRefNo, body);

        if (!secVerifyRes.getSuccess())
            throw new UnauthorizedException(body.getRequestId(), verifyByRefNo, secVerifyRes.getMessages(),
                    "Data request : " + body + ", Error : " + secVerifyRes.getMessages());

        TxnHisResV1 txnHisRes;
        try {
            TxnHistoryV1 txnHistory = txnHistoryRepository.findTxnHisByRefNo(body.getRefNo());

            if (txnHistory == null) {
                return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, verifyByRefNo,
                        "Invalid referent No", "FAILED_PRECONDITION");
            }

            String refNo = body.getRefNo().trim();
            String language = body.getLanguage().trim();
            String companyId = txnHistory.getCompanyId().trim();
            String functionCode = txnHistory.getFunctionCode().trim().toUpperCase();
            boolean isITMX = "ITMX".equals(companyId);

            txnHisRes = new TxnHisResV1();


            txnHisRes.setFunctionCode(functionCode);
            txnHisRes.setRefNo(txnHistory.getRefNo());
            txnHisRes.setExReferenceNo(txnHistory.getExReferenceNo());
            txnHisRes.setSourceCustNo(txnHistory.getSourceCustNo());
            txnHisRes.setSourceAccountNo(txnHistory.getSourceAccountNo());
            txnHisRes.setSourceAccountName(txnHistory.getSourceAccountName());
            txnHisRes.setSourceCurrency(txnHistory.getSourceCurrency());
            txnHisRes.setBillCurrency(txnHistory.getDestCurrency());
            txnHisRes.setTxnAmount(isITMX && "LAK".equals(txnHistory.getSourceCurrency()) ?
                    txnHistory.getDestAmount() : txnHistory.getTxnAmount());
            txnHisRes.setTxnLcyAmount(txnHistory.getTxnLcyAmount());
            txnHisRes.setFeeAmount(txnHistory.getFeeAmount());
            txnHisRes.setFeeLcyAmount(txnHistory.getFeeLcyAmount());
            txnHisRes.setMemo(txnHistory.getMemo());
            txnHisRes.setImgUrl(txnHistory.getImgUrl());
            txnHisRes.setTxnDateTime(txnHistory.getTxnDateTime());
            txnHisRes.setProvinceId("");
            txnHisRes.setBillCode(companyId);

            BankList bankList = switch (language) {
                case "LA" -> bankListService.getBankByBankCodeLA(body.getRequestId(), "JDB");
                case "TH" -> bankListService.getBankByBankCodeTH(body.getRequestId(), "JDB");
                case "CN" -> bankListService.getBankByBankCodeCN(body.getRequestId(), "JDB");
                case "RU" -> bankListService.getBankByBankCodeRU(body.getRequestId(), "JDB");
                default -> bankListService.getBankByBankCode(body.getRequestId(), "JDB");
            };
            txnHisRes.setSourceBankName(bankList.getBankFullName());

            populateTransactionDetails(txnHisRes, txnHistory, refNo, language, companyId, functionCode, isITMX);

            String proID = StringUtils.isBlank(txnHisRes.getProvinceId()) ? "0" : txnHisRes.getProvinceId();

            if (isITMX) {
                txnHisRes.setDestName(txnHistory.getBillDesc());
            } else {
                GetDestNameResV1 destName = destNameServiceV1.GetDestName(functionCode, companyId, proID,
                        language, txnHisRes.getRefNo().trim());
                txnHisRes.setDestName(destName.getDestName());
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceUnavailableException(body.getRequestId(), verifyByRefNo, "Service Unavailable",
                    e.getMessage());
        }


        loggingService.logDebug(body.getRequestId(), destAccount, "VerifyByRefNo Response", "Response", txnHisRes);
        return txnHisRes;
    }

    private void populateTransactionDetails(TxnHisResV1 res, TxnHistoryV1 txn, String refNo, String language, 
            String companyId, String functionCode, boolean isITMX) {
        switch (functionCode) {
            case "TRF":
                if ("JDB".equalsIgnoreCase(companyId)) {
                    res.setDestCustNo(txn.getDestCustNo());
                    res.setBillNo(txn.getDestAccountNo());
                    res.setBillName(txn.getDestAccountName());
                } else {
                    res.setBillNo(txn.getBillNo());
                    res.setBillName(txn.getBillName());
                }
                break;
            case "QRP":
                res.setDestCustNo(isITMX ? "" : txn.getDestCustNo());
                res.setBillNo(isITMX ? "" : txn.getDestAccountNo());
                res.setBillName(txn.getBillName());
                break;
            case "ELP", "WTP":
                res.setBillNo(txn.getBillNo());
                res.setBillName(txn.getBillName());
                res.setProvinceId(txn.getProvinceId());
                break;
            case "TXP":
                res.setBillId(txn.getBillCode());
                res.setBillNo(txn.getBillNo());
                res.setBillName(txn.getBillName());
                break;
            case "SCP":
                populateSchoolPaymentDetails(res, txn, refNo, language);
                break;
            case "WLP":
                res.setBillId(txn.getBillNo());
                res.setBillNo(txn.getBillCode());
                res.setBillName(txn.getBillName());
                res.setDestCustNo(txn.getDestCustNo());
                break;
            case "RTP":
                res.setPlateNo(txn.getBillCode());
                res.setPlateName(txn.getBillName());
                res.setVhcTypeName(txn.getCardType());
                res.setVhcBrand(companyId);
                res.setCc(txn.getBillNumber());
                res.setChassicNo(txn.getBillNo());
                res.setEngNo(txn.getCardDes());
                res.setModelNo(txn.getBillDesc());
                res.setFeeYear(txn.getRemark());
                res.setProvinceId(txn.getProvinceId());
                res.setPlateType(txn.getCol_00());
                res.setFineAmount(txn.getCol_01() == null ? BigDecimal.ZERO : new BigDecimal(txn.getCol_01()));
                break;
            case "LTP":
                populateLandTaxDetails(res, txn);
                break;
            case "INS":
                populateInsuranceDetails(res, txn);
                break;
            default:
                res.setBillNo(txn.getBillNo());
                res.setBillName(txn.getBillName());
        }
    }

    private void populateSchoolPaymentDetails(TxnHisResV1 res, TxnHistoryV1 txn, String refNo, String language) {
        res.setBillId(txn.getBillCode());
        res.setBillNo(txn.getBillNo());
        res.setBillName(txn.getBillName());
        
        GetSchoolPaymentHis gsp = getSchoolPaymentHisService.getSchoolPaymentHistory(refNo);
        res.setStudentId(gsp.getStudentId());
        res.setStudentName(gsp.getStudentName());
        res.setStudentClass(gsp.getStudentClass());
        res.setStudentTerm(gsp.getStudentTerm());
        res.setStudentYear(gsp.getStudentYear());
        res.setBranchName(gsp.getBranchName());
        res.setRegisterAmount(gsp.getRegisterAmount());
        res.setDomitoryAmount(gsp.getDomitoryAmount());

        GetSchoolList schoolList = getSchoolListService.getSchoolLists(gsp.getSchoolCode().trim(), language);
        res.setSchoolCode(gsp.getSchoolCode());
        res.setSchoolName(schoolList.getSchoolName());
    }

    private void populateLandTaxDetails(TxnHisResV1 res, TxnHistoryV1 txn) {
        GetLandTaxInfo landTaxInfo = getLandTaxInfoRepo.getLandTaxInfo(txn.getRefNo());

        res.setLandDocumentId(landTaxInfo.getDocumentId());
        res.setLandOwnerName(landTaxInfo.getOwnerName());
        res.setVillageId(landTaxInfo.getVillageId());
        res.setVillageName(landTaxInfo.getVillageName());
        res.setCityId(landTaxInfo.getCityId());
        res.setCityName(landTaxInfo.getCityName());
        res.setProvinceId(landTaxInfo.getProId());
        res.setProvinceName(landTaxInfo.getProName());
        res.setLandMapNo(landTaxInfo.getMapNo());
        res.setLandMapSeqNo(landTaxInfo.getSeqNo());
        res.setLandSn(landTaxInfo.getSn());
        res.setLandBarCode(landTaxInfo.getBarCode());
        res.setTotalLandTax(landTaxInfo.getTotalTax());
        res.setTotalLandFine(landTaxInfo.getTotalFine());
        res.setLandTaxYear(landTaxInfo.getTaxYear());

        var details = getLandDetailsRepo.getLandDetails(landTaxInfo.getTrnRefNo(), landTaxInfo.getDocumentId());
        var payAbleList = details.stream()
                .map(detail -> {
                    PayAbleTaxDetail payable = new PayAbleTaxDetail();
                    payable.setLandType(detail.getLandType());
                    payable.setLandArea(detail.getLandArea());
                    payable.setLandSubArea(detail.getLandSubArea());
                    payable.setLandCategory(detail.getLandCategory());
                    payable.setLandSubCategory(detail.getLandSubCatogory());
                    payable.setSurFace(detail.getSurFace());
                    payable.setTaxAmount(detail.getTaxAmount());
                    payable.setDescription(detail.getDesc());
                    payable.setTaxRate(detail.getTaxRate());
                    payable.setFineAmount(detail.getFineAmount());
                    payable.setFineNote(detail.getFineNote());
                    return payable;
                })
                .toList();
        res.setLandTaxDetails(payAbleList);
    }

    private void populateInsuranceDetails(TxnHisResV1 res, TxnHistoryV1 txn) {
        InsurancePaymentInfo insuranceInfo = insurancePaymentInfoRepo.findInsurance(txn.getRefNo());
        
        Insurance insurance = new Insurance();
        insurance.setVehicleCode(insuranceInfo.getVehicleCode());
        insurance.setVehicleName(insuranceInfo.getVehicleName());
        insurance.setPackageCode(insuranceInfo.getPackageCode());
        insurance.setPackageName(insuranceInfo.getPackageName());
        insurance.setPhoneNumber(insuranceInfo.getPhoneNumber());
        insurance.setPremium(insuranceInfo.getPremium());
        insurance.setPaid(insuranceInfo.getPaid());
        insurance.setDiscount(insuranceInfo.getDiscount());
        insurance.setReferralCode(insuranceInfo.getReferralCode());
        insurance.setCertificateNo(insuranceInfo.getCertificateNo());
        insurance.setInsuredName(insuranceInfo.getInsuredName());
        insurance.setInsuredIdType(insuranceInfo.getInsuredIdType());
        insurance.setInsuredIdNo(insuranceInfo.getInsuredIdNo());
        insurance.setInsuredBirthday(insuranceInfo.getDob());
        res.setInsurance(insurance);
    }



}
