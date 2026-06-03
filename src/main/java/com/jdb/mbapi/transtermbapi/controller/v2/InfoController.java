package com.jdb.mbapi.transtermbapi.controller.v2;

import com.google.gson.Gson;
import com.jdb.mbapi.transtermbapi.controller.Response;
import com.jdb.mbapi.transtermbapi.model.accInfo.ExchangeRate;
import com.jdb.mbapi.transtermbapi.model.accInfo.FeeStructure;
import com.jdb.mbapi.transtermbapi.model.destInfo.v1.DestInfoV1;
import com.jdb.mbapi.transtermbapi.model.destInfo.v2.DestInfoV2;
import com.jdb.mbapi.transtermbapi.model.lapnet.FeelistCny;
import com.jdb.mbapi.transtermbapi.model.lapnet.FeelistLak;
import com.jdb.mbapi.transtermbapi.model.lapnet.FeelistThb;
import com.jdb.mbapi.transtermbapi.model.lapnet.FeelistUsd;
import com.jdb.mbapi.transtermbapi.model.v2.Account.AccNoReqV2;
import com.jdb.mbapi.transtermbapi.model.v2.Account.DestinationAccReq;
import com.jdb.mbapi.transtermbapi.model.v2.Account.SourceReq;
import com.jdb.mbapi.transtermbapi.model.v2.feeAndRate.*;
import com.jdb.mbapi.transtermbapi.model.v2.purpose.PurposeData;
import com.jdb.mbapi.transtermbapi.model.v2.purpose.PurposeReq;
import com.jdb.mbapi.transtermbapi.model.v2.purpose.PurposeRes;
import com.jdb.mbapi.transtermbapi.repository.CheckDestRepositoryV2;
import com.jdb.mbapi.transtermbapi.repository.GetPurposeRepo;
import com.jdb.mbapi.transtermbapi.service.ISO.LapnetServiceISO;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import com.jdb.mbapi.transtermbapi.service.SecurityService;
import com.jdb.mbapi.transtermbapi.service.v1.FeeServiceV1;
import com.jdb.mbapi.transtermbapi.util.fee.V1.GetFeeResNewV1;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyRes;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@Validated
@RequestMapping("/v2")
@RequiredArgsConstructor
public class InfoController {
    @Value("${tdTopup.accountClass}")
    List<String> tdTopupAccountClass;
    @Value("${flexcube.params.tfr.body_prd}")
    String tfrProductCode;

    private final LoggingService loggingService;
    private final SecurityService securityService;
    private final GetPurposeRepo getPurposeRepo;
    private final Response response;
    private final FeeServiceV1 feeServiceV1;
    private final LapnetServiceISO lapnetService;
    private final Gson gson;
    private final CheckDestRepositoryV2 checkDestRepository;


    private static final String purpose = "Purpose";
    private static final String feeRate = "FeeAndRate";

    @PostMapping("/purposes")
    public Object getPurpose(@Valid @RequestBody PurposeReq body) throws Exception {
        loggingService.logDebug(body.getRequestId(), purpose, "Purposes", "Request", body);

        SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), purpose, body);

        // if verify fail
        if (!secVerifyRes.getSuccess()) {
            loggingService.logResError(body.getRequestId(), purpose, String.valueOf(HttpStatus.UNAUTHORIZED.value()), secVerifyRes.getMessages(),
                    "Data request : " + body + ", Error : " + secVerifyRes.getMessages());
            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.UNAUTHORIZED, purpose,
                    secVerifyRes.getMessages(), "UNAUTHENTICATED");
        }


        PurposeRes result = new PurposeRes();

        try {

            PurposeData    purposeData = getPurposeRepo.getPurpose(body.getRequestId(), body.getLanguage());
            if (purposeData.getStatus() < 1)
                return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.NOT_FOUND, purpose,
                        purposeData.getMessage(), "NOT_FOUND");

            result.setPurposes(purposeData.getPurposeInfo());
        } catch (Exception e) {
            e.printStackTrace();
            loggingService.logResError(body.getRequestId(), purpose, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());
            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, purpose, "Service Unavailable", "UNAVAILABLE");
        }

        loggingService.logDebug(body.getRequestId(), purpose, "Purpose Response", "Response", result);
        return result;
    }


    @PostMapping("/feeAndrate")
    public Object getFeeRate(@Valid @RequestBody FeesRateReq body) throws Exception {
        loggingService.logDebug(body.getRequestId(), feeRate, "Get fee And rate", "Request", body);
        SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), feeRate, body);
        // if verify fail
        if (!secVerifyRes.getSuccess()) {
            loggingService.logResError(body.getRequestId(), feeRate, String.valueOf(HttpStatus.UNAUTHORIZED.value()), secVerifyRes.getMessages(), "Data request : " + body + ", Error : " + secVerifyRes.getMessages());
            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.UNAUTHORIZED, feeRate, secVerifyRes.getMessages(), "UNAUTHENTICATED");
        }
        FeeRateRes result = new FeeRateRes();

        GetFeeResNewV1 feeRes = feeServiceV1.getFeeNewV1(body);

        loggingService.logInfo(body.getRequestId(), feeRate, "Get fee and rate", "Response", feeRes);
        if (!feeRes.getStatus()) {
            return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, feeRate, "Transaction fail, can not get fee", "FAILED_PRECONDITION");
        }
        if (body.getDestination().getBankCode().equals("JDB")) {
            try {
                DailyQuota quota = new DailyQuota();
                quota.setCurrency(body.getSource().getCurrency());
                quota.setAmount(String.valueOf(feeRes.getTxnLimitPerDay()));

                PerTransferLimit limit = new PerTransferLimit();
                limit.setCurrency(body.getSource().getCurrency());
                limit.setAmount(feeRes.getTxnLimitPerTxn().compareTo(BigDecimal.ZERO) == 0 ? feeRes.getTxnLimitPerDay().toString() : String.valueOf(feeRes.getTxnLimitPerTxn()));

                List<ExchangeRates> rates = new ArrayList<>();
                for (ExchangeRate e : feeRes.getExchangeRate()) {
                    ExchangeRates rate = new ExchangeRates();
                    rate.setFromCurrency(e.getSourceCurrency());
                    rate.setToCurrency(e.getDestCurrency());
                    rate.setRate(String.valueOf(e.getRate()));
                    rates.add(rate);
                }
                DestInfoV2 destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSource().getCurrency(), body.getSource().getNumber(),
                        body.getDestination().getNumber(), body.getDestination().getCurrency(), body.getLanguage(), tfrProductCode, body.getSource().getCif());
                if (destInfo.getStatus() < 1) {
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, feeRate,
                            destInfo.getMessage(), "FAILED_PRECONDITION");
                }
                List<FixedFees> fees = new ArrayList<>();
                FeeMin min = new FeeMin();
                FeeMax max = new FeeMax();
                if (!tdTopupAccountClass.contains(destInfo.getAccountClass())) {
                    for (FeeStructure f : feeRes.getFeeList().get(0).getList()) {
                        FixedFees fee = new FixedFees();
                        fee.setCurrency(feeRes.getFeeList().get(0).getCurrency());
                        fee.setAtLeast(String.valueOf(f.getFrom()));
                        fee.setAmount(String.valueOf(f.getFeeAmount()));
                        fees.add(fee);
                    }
                    if (!feeRes.getPercentageFees().isEmpty()) {
                        List<PercentageFees> percent = new ArrayList<>();
                        for (PercentageFees p : feeRes.getPercentageFees()) {
                            PercentageFees per = new PercentageFees();
                            per.setCurrency(p.getCurrency());
                            per.setAtLeast(p.getAtLeast());
                            per.setPercent(p.getPercent());
                            percent.add(per);
                        }
                        result.setPercentageFees(percent);
                    }

                    min.setCurrency(feeRes.getFeeMin().getCurrency());
                    min.setAmount(feeRes.getFeeMin().getAmount());

                    max.setCurrency(feeRes.getFeeMax().getCurrency());
                    max.setAmount(feeRes.getFeeMax().getAmount());
                } else {
                    FixedFees fee = new FixedFees();
                    fee.setCurrency(feeRes.getFeeList().get(0).getCurrency());
                    fee.setAtLeast("1");
                    fee.setAmount("0");
                    fees.add(fee);

                    min.setCurrency(feeRes.getFeeMin().getCurrency());
                    min.setAmount("0");

                    max.setCurrency(feeRes.getFeeMax().getCurrency());
                    max.setAmount("0");

                }

                result.setDailyQuota(quota);
                result.setPerTransferLimit(limit);
                result.setExchangeRates(rates);
                result.setFixedFees(fees);
                result.setFeeMin(min);
                result.setFeeMax(max);
                result.setAttachment(feeRes.getAttachment());

            } catch (Exception e) {
                e.printStackTrace();
                loggingService.logResError(body.getRequestId(), feeRate, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());
                return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.SERVICE_UNAVAILABLE, feeRate, "Service Unavailable", "UNAVAILABLE");
            }
        } else {
            // other Bank

            if (body.getType().equals("TRF")) {
                try {

                    AccNoReqV2 accNoReqV2 = setAccNoReqV2(body);

                    DestInfoV1 destInfoLapnet = lapnetService.inquiry(accNoReqV2);

                    loggingService.logDebug(body.getRequestId(), feeRate, "Get fee and rate", "Response", destInfoLapnet);
                    if (destInfoLapnet.getStatus() == 0) {
                        return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, feeRate, destInfoLapnet.getMessage(), "FAILED_PRECONDITION");
                    }
                    if (!destInfoLapnet.getCurrency().contains(body.getSource().getCurrency())) {
                        return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, feeRate, "Source currency not allow", "FAILED_PRECONDITION");
                    }

                   // String feeLists = null;
                    List<FixedFees> fees = new ArrayList<>();
                    List<PercentageFees> percent = new ArrayList<>();


                    if (destInfoLapnet.getCurrency().contains(body.getSource().getCurrency()) && body.getSource().getCurrency().equals("LAK")) {

                        FeelistLak feelistLak = gson.fromJson(destInfoLapnet.getFeeList().toString(), FeelistLak.class);

                        if (feelistLak != null) {
                            for (int i = 0; i < feelistLak.getLAK().size(); i++) {
                                FixedFees fee = new FixedFees();
                                fee.setCurrency(destInfoLapnet.getCurrency());
                                fee.setAtLeast(String.valueOf(feelistLak.getLAK().get(i).getFrom()));
                                fee.setAmount(String.valueOf(feelistLak.getLAK().get(i).getFeeamount()));
                                fees.add(fee);
                            }
                        }
                    }



                    if (destInfoLapnet.getCurrency().contains(body.getSource().getCurrency()) && body.getSource().getCurrency().equals("USD")) {
                       // feeLists = gson.toJson(destInfoLapnet.getFeeList());

                        FeelistUsd feelistUsd = gson.fromJson(destInfoLapnet.getFeeList().toString(), FeelistUsd.class);
                        //System.out.println(feelistUsd);
                        if (feelistUsd != null) {
                            for (int i = 0; i < feelistUsd.getUSD().size(); i++) {
                                if (feelistUsd.getUSD().get(i).getFeeamount().compareTo(BigDecimal.ZERO) > 0) {
                                    FixedFees fee = new FixedFees();
                                    fee.setCurrency(destInfoLapnet.getCurrency());
                                    fee.setAtLeast(String.valueOf(feelistUsd.getUSD().get(i).getFrom()));
                                    fee.setAmount(String.valueOf(feelistUsd.getUSD().get(i).getFeeamount()));
                                    fees.add(fee);
                                } else {
                                    PercentageFees per = new PercentageFees();
                                    per.setCurrency(destInfoLapnet.getCurrency());
                                    per.setAtLeast(feelistUsd.getUSD().get(i).getFrom().toString());
                                    per.setPercent(feelistUsd.getUSD().get(i).getFeepercent().toString());
                                    percent.add(per);
                                }

                            }
                        }
                    }
                    if (destInfoLapnet.getCurrency().contains(body.getSource().getCurrency()) && body.getSource().getCurrency().equals("THB")) {
                      //  feeLists = gson.toJson(destInfoLapnet.getFeeList());

                        FeelistThb feelistThb = gson.fromJson(destInfoLapnet.getFeeList().toString(), FeelistThb.class);
                        //System.out.println(feelistThb);
                        if (feelistThb != null) {
                            for (int i = 0; i < feelistThb.getTHB().size(); i++) {
                                if (feelistThb.getTHB().get(i).getFeeamount().compareTo(BigDecimal.ZERO) > 0) {
                                    FixedFees fee = new FixedFees();
                                    fee.setCurrency(destInfoLapnet.getCurrency());
                                    fee.setAtLeast(String.valueOf(feelistThb.getTHB().get(i).getFrom()));
                                    fee.setAmount(String.valueOf(feelistThb.getTHB().get(i).getFeeamount()));
                                    fees.add(fee);
                                } else {
                                    PercentageFees per = new PercentageFees();
                                    per.setCurrency(destInfoLapnet.getCurrency());
                                    per.setAtLeast(feelistThb.getTHB().get(i).getFrom().toString());
                                    per.setPercent(feelistThb.getTHB().get(i).getFeepercent().toString());
                                    percent.add(per);
                                }

                            }
                        }
                    }



                    if (destInfoLapnet.getCurrency().contains(body.getSource().getCurrency()) && body.getSource().getCurrency().equals("CNY")) {
                       // feeLists = gson.toJson(destInfoLapnet.getFeeList());

                        FeelistCny feelistCny = gson.fromJson(destInfoLapnet.getFeeList().toString(), FeelistCny.class);
                        //System.out.println(feelistLak);
                        if (feelistCny != null) {
                            for (int i = 0; i < feelistCny.getCNY().size(); i++) {
                                if (feelistCny.getCNY().get(i).getFeeamount().compareTo(BigDecimal.ZERO) > 0) {
                                    FixedFees fee = new FixedFees();
                                    fee.setCurrency(destInfoLapnet.getCurrency());
                                    fee.setAtLeast(String.valueOf(feelistCny.getCNY().get(i).getFrom()));
                                    fee.setAmount(String.valueOf(feelistCny.getCNY().get(i).getFeeamount()));
                                    fees.add(fee);
                                } else {
                                    PercentageFees per = new PercentageFees();
                                    per.setCurrency(destInfoLapnet.getCurrency());
                                    per.setAtLeast(feelistCny.getCNY().get(i).getFrom().toString());
                                    per.setPercent(feelistCny.getCNY().get(i).getFeepercent().toString());
                                    percent.add(per);
                                }

                            }
                        }
                    }

                    DailyQuota quota = new DailyQuota();
                    quota.setCurrency(destInfoLapnet.getCurrency());
                    quota.setAmount(String.valueOf(feeRes.getTxnLimitPerDay()));

                    PerTransferLimit limit = new PerTransferLimit();
                    limit.setCurrency(body.getSource().getCurrency());
                    limit.setAmount(String.valueOf(feeRes.getTxnLimitPerTxn()));

                    List<ExchangeRates> rates = new ArrayList<>();
                    for (ExchangeRate e : feeRes.getExchangeRate()) {
                        ExchangeRates rate = new ExchangeRates();
                        rate.setFromCurrency(e.getSourceCurrency());
                        rate.setToCurrency(e.getDestCurrency());
                        rate.setRate(String.valueOf(e.getRate()));
                        rates.add(rate);
                    }


                    FeeMin min = new FeeMin();
                    min.setCurrency(feeRes.getFeeMin().getCurrency());
                    min.setAmount(feeRes.getFeeMin().getAmount());
                    FeeMax max = new FeeMax();
                    max.setCurrency(feeRes.getFeeMax().getCurrency());
                    max.setAmount(feeRes.getFeeMax().getAmount());

                    result.setDailyQuota(quota);
                    result.setPerTransferLimit(limit);
                    result.setExchangeRates(rates);
                    result.setFixedFees(fees);
                    result.setPercentageFees(percent);
                    result.setFeeMin(min);
                    result.setFeeMax(max);
                    result.setAttachment(feeRes.getAttachment());

                } catch (Exception e) {
                    e.printStackTrace();
                    loggingService.logResError(body.getRequestId(), feeRate, String.valueOf(HttpStatus.BAD_REQUEST.value()), e.getMessage(), e.getLocalizedMessage());
                    return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.SERVICE_UNAVAILABLE, feeRate, "Service Unavailable", "UNAVAILABLE");
                }
            } else {
                return response.buildErrorResponseEntityV2(body.getRequestId(), HttpStatus.BAD_REQUEST, feeRate, "Invalid Transaction type", "FAILED_PRECONDITION");
            }
        }

        loggingService.logDebug(body.getRequestId(), feeRate, "Get fee and rate", "Response", result);
        return result;
    }

    private static AccNoReqV2 setAccNoReqV2(FeesRateReq body) {
        AccNoReqV2  accNoReqV2 = new AccNoReqV2();
        accNoReqV2.setRequestId(body.getRequestId());
        accNoReqV2.setType(body.getType());
        accNoReqV2.setExternalReference(body.getExternalReference());
        accNoReqV2.setSource(new SourceReq(body.getSource().getCif(), body.getSource().getNumber(), body.getSource().getCurrency()));
        accNoReqV2.setDestination(new DestinationAccReq(body.getDestination().getNumber(), body.getDestination().getBankCode()));
        return accNoReqV2;
    }
}
