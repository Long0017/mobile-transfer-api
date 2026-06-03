package com.jdb.mbapi.transtermbapi.controller.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.jdb.mbapi.transtermbapi.controller.Response;
import com.jdb.mbapi.transtermbapi.domain.BankList;
import com.jdb.mbapi.transtermbapi.domain.v1.AccountListResponseResultV1;
import com.jdb.mbapi.transtermbapi.domain.v1.AccountListV1;
import com.jdb.mbapi.transtermbapi.domain.v1.TxnHistoryV1;
import com.jdb.mbapi.transtermbapi.exception.InvalidInputException;
import com.jdb.mbapi.transtermbapi.exception.NotFoundException;
import com.jdb.mbapi.transtermbapi.exception.ServiceUnavailableException;
import com.jdb.mbapi.transtermbapi.exception.UnauthorizedException;
import com.jdb.mbapi.transtermbapi.model.accInfo.V1.FeeListInfoV1;
import com.jdb.mbapi.transtermbapi.model.accInfo.V1.FeeStructureV1;
import com.jdb.mbapi.transtermbapi.model.accInfo.V1.SourceAccountInfoV1;
import com.jdb.mbapi.transtermbapi.model.destInfo.v1.DestInfoV1;
import com.jdb.mbapi.transtermbapi.model.lapnet.FeelistCny;
import com.jdb.mbapi.transtermbapi.model.lapnet.FeelistLak;
import com.jdb.mbapi.transtermbapi.model.lapnet.FeelistThb;
import com.jdb.mbapi.transtermbapi.model.lapnet.FeelistUsd;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.AccNoReqV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.AccNoResV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.BankListReqV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.GetDestNameResV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.TxnHisReqV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.TxnHisResV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax.GetLandDetails;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax.GetLandTaxInfo;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax.PayAbleTaxDetail;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.school.GetSchoolList;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.school.GetSchoolPaymentHis;
import com.jdb.mbapi.transtermbapi.repository.v1.CheckDestRepositoryV1;
import com.jdb.mbapi.transtermbapi.repository.v1.TxnHistoryRepositoryV1;
import com.jdb.mbapi.transtermbapi.repository.v1.landTax.GetLandDetailsRepo;
import com.jdb.mbapi.transtermbapi.repository.v1.landTax.GetLandTaxInfoRepo;
import com.jdb.mbapi.transtermbapi.service.*;
import com.jdb.mbapi.transtermbapi.service.v1.AccountListServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.BankListServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.FeeServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.GetDestNameServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.GetProvinceService;
import com.jdb.mbapi.transtermbapi.service.v1.LapnetServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.school.GetSchoolListService;
import com.jdb.mbapi.transtermbapi.service.v1.school.GetSchoolPaymentHisService;
import com.jdb.mbapi.transtermbapi.util.fee.V1.GetFeeResV1;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyRes;

import io.micrometer.core.instrument.util.StringUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;



import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/v1/getInfo")
@Validated
@Slf4j
public class AccountControllerV1 {
	@Value("${flexcube.params.tfr.body_prd}")
	String tfrProductCode;

	@Value("${flexcube.params.lapnet.body_prd}")
	String lapProductCode;

	@Value("${log.debug}")
	Boolean debug;

	@Autowired
	ObjectMapper jsonMapper; // JSON Mapper

	@Autowired
	private SecurityService securityService;

	@Autowired
	private LoggingService loggingService;

	@Autowired
	private Response response;

	@Autowired
	private BankListServiceV1 bankListService;

	@Autowired
	private AccountListServiceV1 accountListService;

	@Autowired
	private CheckDestRepositoryV1 checkDestRepository;

	@Autowired
	private TxnHistoryRepositoryV1 txnHistoryRepository;

	@Autowired
	private FeeServiceV1 feeService;

	@Autowired
	LapnetServiceV1 lapnetService;

	@Autowired
	GetProvinceService getProvinceService;

	@Autowired
	GetDestNameServiceV1 destNameServiceV1;

	@Autowired
	GetSchoolListService getSchoolListService;
	@Autowired
	GetSchoolPaymentHisService getSchoolPaymentHisService;

	@Autowired
	GetLandTaxInfoRepo getLandTaxInfoRepo;

	@Autowired
	GetLandDetailsRepo getLandDetailsRepo;

	@Autowired
	Gson gson;


	final String bankList = "bankList";

	@PostMapping("/bankList")
	public ResponseEntity<?> getBankList(@Valid @RequestBody BankListReqV1 body) throws Exception {
		// verify token, signHash and data
		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), bankList, body);
		// if verify fail
		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), bankList, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());
		// end Security service verify data for request

		List<BankList> result = new ArrayList<>();

		try {

			if (body.getLanguage().equals("EN")) {
				result = bankListService.getBankList(body);
			} else if (body.getLanguage().equals("LA")) {
				result = bankListService.getBankListLA(body);
			} else if (body.getLanguage().equals("TH")) {
				result = bankListService.getBankListTH(body);
			} else if (body.getLanguage().equals("CN")) {
				result = bankListService.getBankListCN(body);

			} else if (body.getLanguage().equals("RU")) {
				result = bankListService.getBankListRU(body);
			} else {
				result = bankListService.getBankList(body);
			}
		
			if (result.size() < 1) {
				return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.NOT_FOUND, bankList,
						"Data not found");
			}

		} catch (Exception e) {
			e.printStackTrace();
			throw new ServiceUnavailableException(body.getRequestId(), bankList, "", e.getMessage());
		}

		// final result
		return response.buildResponseEntity(bankList, body.getRequestId(), result);
	}

	final String destAccount = "destAccount";

	@PostMapping("/destAccount")
	public ResponseEntity<?> getDestAccount(@Valid @RequestBody AccNoReqV1 body) throws Exception {


		loggingService.logDebug(body.getRequestId(), destAccount, "DestAccount", "Request", body);

		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), destAccount, body);



		// if verify fail
		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), destAccount, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());
		// end Security service verify data for request

		// Destination Account Info
		List<AccNoResV1> result = new ArrayList<>();
		AccNoResV1 accNoRes = new AccNoResV1();
		// AccountListV1 accountList = new AccountListV1();
		AccountListResponseResultV1 accountList = new AccountListResponseResultV1();
		// set for default get rate
		accountList.setCurrency(body.getSourceCurrency());
		List<AccountListV1> accountLists = new ArrayList<AccountListV1>();
		List<AccountListResponseResultV1> account_Lists = new ArrayList<AccountListResponseResultV1>();

		// Source Account Info
		List<SourceAccountInfoV1> sourceAccountInfos = new ArrayList<>();
		SourceAccountInfoV1 sourceAccountInfo = new SourceAccountInfoV1();

		BankList bankList = new BankList();
		String bankList11 = null;
		GetFeeResV1 getFeeRes = new GetFeeResV1();
		try {
			if (body.getDestBankCode().equals("JDB") || body.getDestBankCode() == "JDB") {
				// JDB bank P2P
				if (body.getTxnType().equals("P2P") || body.getTxnType() == "P2P") {
					try {
						// destination account
				
						accountLists = accountListService.getAccListByCust(destAccount, body);

					
						loggingService.logInfo(body.getRequestId(), destAccount, "accountLists", "Response",
								accountLists);

						if (accountLists.size() < 1)
							// throw new InvalidInputException(body.getRequestId(), destAccount,
							// "Invalid Destination Account No", "");
							return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST,
									destAccount, "Invalid Destination Account No");

						for (int i = 0; i < accountLists.size(); i++) {
							AccountListResponseResultV1 accountList1 = new AccountListResponseResultV1();
							accountList1.setAccountNo(accountLists.get(i).getAccountNo());
							accountList1.setAccountName(accountLists.get(i).getAccountName());
							accountList1.setCurrency(accountLists.get(i).getCurrency());
							accountList1.setAccountType(accountLists.get(i).getAccountType());
							accountList1.setCustNo(accountLists.get(i).getCustNo());

							if (body.getLanguage().equals("EN")) {
								bankList = bankListService.getBankByBankCode(body.getRequestId(),
										body.getDestBankCode());
							}
							if (body.getLanguage().equals("LA")) {
								bankList = bankListService.getBankByBankCodeLA(body.getRequestId(),
										body.getDestBankCode());
							}
							if (body.getLanguage().equals("TH")) {
								bankList = bankListService.getBankByBankCodeTH(body.getRequestId(),
										body.getDestBankCode());
							}
							if (body.getLanguage().equals("CN")) {
								bankList = bankListService.getBankByBankCodeCN(body.getRequestId(),
										body.getDestBankCode());
							}
							if (body.getLanguage().equals("RU")) {
								bankList = bankListService.getBankByBankCodeRU(body.getRequestId(),
										body.getDestBankCode());
							}

							loggingService.logInfo(body.getRequestId(), destAccount, "bankList", "Response", bankList);

							accountList1.setBankCode(bankList.getBankCode());
							accountList1.setBankName(bankList.getBankFullName());
							account_Lists.add(accountList1);
						}

					} catch (Exception e) {
						e.printStackTrace();
						throw new ServiceUnavailableException(body.getRequestId(), destAccount, "Service Unavailable",
								e.getMessage());
					}

				}
				// JDB bank TRANSFER
				else if (body.getTxnType().equals("TRF") || body.getTxnType() == "TRF") {
					DestInfoV1 destInfo = new DestInfoV1();
					try {
						

						destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSourceCurrency(),
								body.getDestAccountNo(), "0", body.getLanguage(), tfrProductCode);

				

						loggingService.logInfo(body.getRequestId(), destAccount, "destInfo", "Response", destInfo);

						 log.info("destInfo: {}", destInfo.toString());

						if (destInfo.getStatus() < 1) {
							return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST,
									destAccount, destInfo.getMessage());
						}

						// get data
						accountList.setAccountNo(destInfo.getAccountNo());
						accountList.setAccountName(destInfo.getAccountName());
						accountList.setCurrency(destInfo.getCurrency());
						accountList.setAccountType(destInfo.getAccountType());
						accountList.setCustNo(destInfo.getCustNo());
						accountList.setBankCode(destInfo.getBankCode());
						accountList.setBankName(destInfo.getBankName());
						account_Lists.add(accountList);

					} catch (Exception e) {
						e.printStackTrace();
						throw new ServiceUnavailableException(body.getRequestId(), destAccount, "Service Unavailable",
								e.getMessage());
					}
				}
				// Not support
				else {

					return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount,
							"Invalid Transaction type");
				}



				try {

					getFeeRes = feeService.getFee(body, accountList.getCurrency());

					loggingService.logDebug(body.getRequestId(), destAccount, "GetFee", "Response", getFeeRes);
					if (!getFeeRes.getStatus()) {
						return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Transaction fail, can not get fee");
					}

					sourceAccountInfo.setTxnLimitPerDay(getFeeRes.getTxnLimitPerDay());
					sourceAccountInfo.setExchangeRate(getFeeRes.getExchangeRate());
					sourceAccountInfo.setFeeList(getFeeRes.getFeeList());

				} catch (InvalidInputException e) {
					e.printStackTrace();
					throw new ServiceUnavailableException(body.getRequestId(), destAccount, "Service Unavailable", e.getMessage());
				}


			}
			// Other bank
			else {
				DestInfoV1 destInfoLapnet = new DestInfoV1();
				if (body.getTxnType().equals("TRF") || body.getTxnType() == "TRF") {



					try {
				

						destInfoLapnet = lapnetService.getOtherBank(body);

					//	System.out.println(destInfoLapnet);

						loggingService.logDebug(body.getRequestId(), destAccount, "destInfoLapnet", "Response", destInfoLapnet);


						if (destInfoLapnet.getStatus().equals(0) || destInfoLapnet.getStatus().toString() == "0") {
							return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Destination Error");
						}

						if (!destInfoLapnet.getCurrency().contains(body.getSourceCurrency())) {
							return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Source currency not allow");
						}



						String feeLists=null;
						FeeListInfoV1 feeListInfoV1=new FeeListInfoV1();
						List<FeeListInfoV1> feeListInfoV1s=new ArrayList<>();
						List<FeeStructureV1> feeStructureV1List=new ArrayList<>();

						if(destInfoLapnet.getCurrency().contains(body.getSourceCurrency()) && body.getSourceCurrency().equals("USD")){
							feeLists=gson.toJson(destInfoLapnet.getFeeList());

							FeelistUsd feelistUsd=gson.fromJson(feeLists, FeelistUsd.class);
							//System.out.println(feelistUsd);
							if(feelistUsd!=null){
								for (int i = 0; i < feelistUsd.getUSD().size(); i++) {
									FeeStructureV1 feeStructureV1=new FeeStructureV1();
									feeStructureV1.setFrom(feelistUsd.getUSD().get(i).getFrom());
									feeStructureV1.setFeeAmount(feelistUsd.getUSD().get(i).getFeeamount());
									feeStructureV1List.add(feeStructureV1);
								}
							}
							feeListInfoV1.setList(feeStructureV1List);

						}
						if(destInfoLapnet.getCurrency().contains(body.getSourceCurrency()) && body.getSourceCurrency().equals("THB")){
							feeLists=gson.toJson(destInfoLapnet.getFeeList());

							FeelistThb feelistThb=gson.fromJson(feeLists, FeelistThb.class);
							//System.out.println(feelistThb);
							if(feelistThb!=null){
								for (int i = 0; i < feelistThb.getTHB().size(); i++) {
									FeeStructureV1 feeStructureV1=new FeeStructureV1();
									feeStructureV1.setFrom(feelistThb.getTHB().get(i).getFrom());
									feeStructureV1.setFeeAmount(feelistThb.getTHB().get(i).getFeeamount());
									feeStructureV1List.add(feeStructureV1);
								}
							}
							feeListInfoV1.setList(feeStructureV1List);
						}

						if(destInfoLapnet.getCurrency().contains(body.getSourceCurrency()) && body.getSourceCurrency().equals("LAK")){
							feeLists=gson.toJson(destInfoLapnet.getFeeList());

							FeelistLak feelistLak=gson.fromJson(feeLists, FeelistLak.class);
							//System.out.println(feelistLak);
							if(feelistLak!=null){
								for (int i = 0; i < feelistLak.getLAK().size(); i++) {
									FeeStructureV1 feeStructureV1=new FeeStructureV1();
									feeStructureV1.setFrom(feelistLak.getLAK().get(i).getFrom());
									feeStructureV1.setFeeAmount(feelistLak.getLAK().get(i).getFeeamount());
									feeStructureV1List.add(feeStructureV1);
								}
							}
							feeListInfoV1.setList(feeStructureV1List);

						}

						if(destInfoLapnet.getCurrency().contains(body.getSourceCurrency()) && body.getSourceCurrency().equals("CNY")){
							feeLists=gson.toJson(destInfoLapnet.getFeeList());

							FeelistCny feelistCny=gson.fromJson(feeLists, FeelistCny.class);
							//System.out.println(feelistLak);
							if(feelistCny!=null){
								for (int i = 0; i < feelistCny.getCNY().size(); i++) {
									FeeStructureV1 feeStructureV1=new FeeStructureV1();
									feeStructureV1.setFrom(feelistCny.getCNY().get(i).getFrom());
									feeStructureV1.setFeeAmount(feelistCny.getCNY().get(i).getFeeamount());
									feeStructureV1List.add(feeStructureV1);
								}
							}
							feeListInfoV1.setList(feeStructureV1List);

						}




						feeListInfoV1.setCurrency(destInfoLapnet.getCurrency());
						feeListInfoV1s.add(feeListInfoV1);
						sourceAccountInfo.setFeeList(feeListInfoV1s);


						// get data
						accountList.setAccountNo(destInfoLapnet.getAccountNo());
						accountList.setAccountName(destInfoLapnet.getAccountName());
						accountList.setCurrency(destInfoLapnet.getCurrency());
						accountList.setAccountType(destInfoLapnet.getAccountType());
						accountList.setCustNo("");
						accountList.setBankCode(destInfoLapnet.getBankCode());
						accountList.setBankName(destInfoLapnet.getBankName());
						account_Lists.add(accountList);

					} catch (Exception e) {
						e.printStackTrace();
						loggingService.logResError(body.getRequestId(), destAccount,
								String.valueOf(HttpStatus.BAD_REQUEST.value()), e.getMessage(),
								e.getLocalizedMessage());
						throw new ServiceUnavailableException(body.getRequestId(), destAccount, "Service Unavailable",
								e.getMessage());
					}


					//todo: get limit of lmps
					try {

						getFeeRes = feeService.getFee(body, accountList.getCurrency());

						loggingService.logDebug(body.getRequestId(), destAccount, "GetFee", "Response", getFeeRes);
						if (!getFeeRes.getStatus()) {
							return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount, "Transaction fail, can not get fee");
						}

						sourceAccountInfo.setTxnLimitPerDay(getFeeRes.getTxnLimitPerDay());
						sourceAccountInfo.setExchangeRate(getFeeRes.getExchangeRate());

					} catch (InvalidInputException e) {
						e.printStackTrace();
						throw new ServiceUnavailableException(body.getRequestId(), destAccount, "Service Unavailable", e.getMessage());
					}


				}

				else {
					return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccount,
							"Invalid Transaction type");
				}
			}

			// source bank name
			if (body.getLanguage().equals("EN")) {
				// bankList = bankListService.getBankByBankCode(body.getRequestId(), "JDB");
				bankList11 = "JOINT DEVELOPMENT BANK";
			}
			if (body.getLanguage().equals("LA")) {
				// bankList = bankListService.getBankByBankCodeLA(body.getRequestId(), "JDB");
				bankList11 = "ທະນາຄານ ຮ່ວມພັດທະນາ";
			}
			if (body.getLanguage().equals("TH")) {
				// bankList = bankListService.getBankByBankCodeTH(body.getRequestId(), "JDB");
				bankList11 = "JOINT DEVELOPMENT BANK";
			}
			if (body.getLanguage().equals("CN")) {
				// bankList = bankListService.getBankByBankCodeCN(body.getRequestId(), "JDB");
				bankList11 = "联合发展银行";
			}
			if (body.getLanguage().equals("RU")) {
				// bankList = bankListService.getBankByBankCodeRU(body.getRequestId(), "JDB");
				bankList11 = "JOINT DEVELOPMENT BANK";
			}
			// set data source Account Info
			sourceAccountInfo.setExReferenceNo(body.getExReferenceNo());
			sourceAccountInfo.setSourceCustNo(getFeeRes.getCustNo());
			sourceAccountInfo.setSourceBankName(bankList11);


			// final data source Account Info
			sourceAccountInfos.add(sourceAccountInfo);

			// Final Destination Account Info
			accNoRes.setDestAccountInfo(account_Lists);
			accNoRes.setSourceAccountInfo(sourceAccountInfos);

		} catch (Exception e) {
			e.printStackTrace();
			throw new ServiceUnavailableException(body.getRequestId(), destAccount, "Service Unavailable",
					e.getMessage());
		}

		// final result data
		result.add(accNoRes);
		loggingService.logDebug(body.getRequestId(), destAccount, "DestAccoutn Response", "Response", result);



		// final result
		return response.buildResponseEntity(destAccount, body.getRequestId(), result);
	}

	final String destAccountP2p = "destAccountP2p";

	@PostMapping("/destAccountP2p")
	public ResponseEntity<?> getDestAccountP2p(@Valid @RequestBody AccNoReqV1 body) throws Exception {
		//log.info(body.toString());
		// verify token, signHash and data
		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), destAccountP2p, body);
		// if verify fail
		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), destAccountP2p, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());
		// end Security service verify data for request
		// Destination Account Info
		List<AccNoResV1> result = new ArrayList<>();
		AccNoResV1 accNoRes = new AccNoResV1();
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
			if (body.getDestBankCode().equals("JDB") || body.getDestBankCode() == "JDB") {
				// JDB bank P2P
				if (body.getTxnType().equals("P2P") || body.getTxnType() == "P2P") {
					DestInfoV1 destInfo = new DestInfoV1();
					try {

						destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSourceCurrency(),
								body.getDestAccountNo(), "0", body.getLanguage(), tfrProductCode);
						//log.info(destInfo.toString());
						loggingService.logInfo(body.getRequestId(), destAccountP2p, "destInfo", "Response", destInfo);

						if (destInfo.getStatus().equals(0) || destInfo.getStatus().toString() == "0") {
							return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST,
									destAccountP2p, destInfo.getMessage());
						}

						// get data
						accountList.setAccountNo(destInfo.getAccountNo());
						accountList.setAccountName(destInfo.getAccountName());
						accountList.setCurrency(destInfo.getCurrency());
						accountList.setAccountType(destInfo.getAccountType());
						accountList.setCustNo(destInfo.getCustNo());
						accountList.setBankCode(destInfo.getBankCode());
						accountList.setBankName(destInfo.getBankName());
						account_Lists.add(accountList);

					} catch (Exception e) {
						e.printStackTrace();
						throw new ServiceUnavailableException(body.getRequestId(), destAccount, "Service Unavailable",
								e.getMessage());
					}
				}
				// Not support
				else {
					return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST,
							destAccountP2p, "Invalid Transaction type");
				}
			} else {

				return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, destAccountP2p,
						"Invalid Bank Code");
			}

			// Source Account Info by fee service
			GetFeeResV1 getFeeRes = new GetFeeResV1();
			try {
				getFeeRes = feeService.getFee(body, accountList.getCurrency());
				//log.info(getFeeRes.toString());
				loggingService.logInfo(body.getRequestId(), destAccountP2p, "GET FEE", "Response", getFeeRes);
				if (!getFeeRes.getStatus()) {
					return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST,
							destAccountP2p, "Transaction fail, Can not get fee");
				}

				BankList bankList = new BankList();

				// source bank name
				if (body.getLanguage().equals("EN")) {
					bankList = bankListService.getBankByBankCode(body.getRequestId(), "JDB");
				}
				if (body.getLanguage().equals("LA")) {
					bankList = bankListService.getBankByBankCodeLA(body.getRequestId(), "JDB");
				}
				if (body.getLanguage().equals("TH")) {
					bankList = bankListService.getBankByBankCodeTH(body.getRequestId(), "JDB");
				}
				if (body.getLanguage().equals("CN")) {
					bankList = bankListService.getBankByBankCodeCN(body.getRequestId(), "JDB");
				}
				if (body.getLanguage().equals("RU")) {
					bankList = bankListService.getBankByBankCodeRU(body.getRequestId(), "JDB");
				}

				// set data source Account Info
				sourceAccountInfo.setExReferenceNo(body.getExReferenceNo());
				sourceAccountInfo.setSourceCustNo(getFeeRes.getCustNo());
				sourceAccountInfo.setSourceBankName(bankList.getBankFullName());
				sourceAccountInfo.setTxnLimitPerDay(getFeeRes.getTxnLimitPerDay());
				sourceAccountInfo.setExchangeRate(getFeeRes.getExchangeRate());
				sourceAccountInfo.setFeeList(getFeeRes.getFeeList());
				// final data source Account Info
				sourceAccountInfos.add(sourceAccountInfo);
			} catch (Exception e) {
				e.printStackTrace();
				throw new ServiceUnavailableException(body.getRequestId(), destAccountP2p, "Service Unavailable",
						e.getMessage());
			}

			// Final Destination Account Info
			accNoRes.setDestAccountInfo(account_Lists);
			accNoRes.setSourceAccountInfo(sourceAccountInfos);

		} catch (NotFoundException e) {
			e.printStackTrace();
			throw new ServiceUnavailableException(body.getRequestId(), destAccountP2p, "Service Unavailable",
					e.getMessage());
		}

		// final result data
		result.add(accNoRes);
		loggingService.logResSuccess(body.getRequestId(), destAccountP2p, result);
		// final result
		return response.buildResponseEntity(destAccountP2p, body.getRequestId(), result);
	}

	final String verifyByRefNo = "verifyByRefNo";

	@PostMapping("/verifyByRefNo")
	public ResponseEntity<?> verifyByRefNo(@Valid @RequestBody TxnHisReqV1 body) throws Exception {

	//	log.info("verifyByRefNo: {}", body.toString());

		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), verifyByRefNo, body);

		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), verifyByRefNo, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());

		TxnHistoryV1 txnHistory = new TxnHistoryV1();

		List<TxnHisResV1> result = new ArrayList<>();
		BankList bankList = new BankList();

		try {
			txnHistory = txnHistoryRepository.findTxnHisByRefNo(body.getRefNo());

			if (txnHistory == null || Objects.isNull(txnHistory) || StringUtils.isBlank(txnHistory.toString())) {
				return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, verifyByRefNo,
						"Invalid referent No");
			}

			TxnHisResV1 txnHisRes = new TxnHisResV1();
			txnHisRes.setFunctionCode(txnHistory.getFunctionCode().toUpperCase());
			txnHisRes.setRefNo(txnHistory.getRefNo());
			txnHisRes.setExReferenceNo(txnHistory.getExReferenceNo());
			txnHisRes.setSourceCustNo(txnHistory.getSourceCustNo());
			txnHisRes.setSourceAccountNo(txnHistory.getSourceAccountNo());
			txnHisRes.setSourceAccountName(txnHistory.getSourceAccountName());
			txnHisRes.setSourceCurrency(txnHistory.getSourceCurrency());
			txnHisRes.setBillCurrency(txnHistory.getDestCurrency());
			txnHisRes.setTxnAmount(txnHistory.getCompanyId().equals("ITMX") && txnHistory.getSourceCurrency().equals("LAK")?txnHistory.getDestAmount(): txnHistory.getTxnAmount());
			txnHisRes.setTxnLcyAmount(txnHistory.getTxnLcyAmount());
			txnHisRes.setFeeAmount(txnHistory.getFeeAmount());
			txnHisRes.setFeeLcyAmount(txnHistory.getFeeLcyAmount());
			txnHisRes.setMemo(txnHistory.getMemo());
			txnHisRes.setImgUrl(txnHistory.getImgUrl());
			txnHisRes.setTxnDateTime(txnHistory.getTxnDateTime());
			txnHisRes.setProvinceId("");
			txnHisRes.setBillCode(txnHistory.getCompanyId());

			// ---get source bank name
			if (body.getLanguage().equals("EN")) {
				bankList = bankListService.getBankByBankCode(body.getRequestId(), "JDB");
			} else if (body.getLanguage().equals("LA")) {
				bankList = bankListService.getBankByBankCodeLA(body.getRequestId(), "JDB");
			} else if (body.getLanguage().equals("TH")) {
				bankList = bankListService.getBankByBankCodeTH(body.getRequestId(), "JDB");
			} else if (body.getLanguage().equals("CN")) {
				bankList = bankListService.getBankByBankCodeCN(body.getRequestId(), "JDB");
			} else if (body.getLanguage().equals("RU")) {
				bankList = bankListService.getBankByBankCodeRU(body.getRequestId(), "JDB");
			} else {
				bankList = bankListService.getBankByBankCode(body.getRequestId(), "JDB");
			}
			txnHisRes.setSourceBankName(bankList.getBankFullName());

			// Transfer
			if (txnHistory.getFunctionCode().trim().toUpperCase().equals("TRF")) {
				if (txnHistory.getCompanyId().trim().toUpperCase().equals("JDB")) { // JDB Transfer
					txnHisRes.setDestCustNo(txnHistory.getDestCustNo());
					txnHisRes.setBillNo(txnHistory.getDestAccountNo());
					txnHisRes.setBillName(txnHistory.getDestAccountName());

				} else { // LAPNET Transfer
					// System.out.println(txnHistory.getCompanyId());
					txnHisRes.setBillNo(txnHistory.getBillNo());
					txnHisRes.setBillName(txnHistory.getBillName());

				}
			} else if (txnHistory.getFunctionCode().trim().toUpperCase().equals("QRP")) { // QRP Payment
				txnHisRes.setDestCustNo(txnHistory.getCompanyId().equals("ITMX")?"":txnHistory.getDestCustNo());
				txnHisRes.setBillNo(txnHistory.getCompanyId().equals("ITMX")?"":txnHistory.getDestAccountNo());
				txnHisRes.setBillName(txnHistory.getBillName());

			} else if (txnHistory.getFunctionCode().trim().toUpperCase().equals("ELP")
					|| txnHistory.getFunctionCode().trim().toUpperCase().equals("WTP")) { // EDL AND WATER Payment
				txnHisRes.setBillNo(txnHistory.getBillNo());
				txnHisRes.setBillName(txnHistory.getBillName());
				txnHisRes.setProvinceId(txnHistory.getProvinceId());

			} else if (txnHistory.getFunctionCode().trim().toUpperCase().equals("TXP")) { // TAX Payment
				txnHisRes.setBillId(txnHistory.getBillCode());
				txnHisRes.setBillNo(txnHistory.getBillNo());
				txnHisRes.setBillName(txnHistory.getBillName());

			} else if (txnHistory.getFunctionCode().trim().toUpperCase().equals("SCP")) {
				txnHisRes.setBillId(txnHistory.getBillCode());
				txnHisRes.setBillNo(txnHistory.getBillNo());
				txnHisRes.setBillName(txnHistory.getBillName());
				// ---get school pay history
				GetSchoolPaymentHis gsp = new GetSchoolPaymentHis();
				gsp = getSchoolPaymentHisService.getSchoolPaymentHistory(body.getRefNo().trim());
				//log.info("GetSchoolPaymentHis: {}", gsp);
				txnHisRes.setStudentId(gsp.getStudentId());
				txnHisRes.setStudentName(gsp.getStudentName());
				txnHisRes.setStudentClass(gsp.getStudentClass());
				txnHisRes.setStudentTerm(gsp.getStudentTerm());
				txnHisRes.setStudentYear(gsp.getStudentYear());
				txnHisRes.setBranchName(gsp.getBranchName());
				txnHisRes.setRegisterAmount(gsp.getRegisterAmount());
				txnHisRes.setDomitoryAmount(gsp.getDomitoryAmount());

				GetSchoolList getSchoolList = new GetSchoolList();
				getSchoolList = getSchoolListService.getSchoolLists(gsp.getSchoolCode().trim(),
						body.getLanguage().trim());

				//log.info("getSchoolList: {}", getSchoolList);

				txnHisRes.setSchoolCode(gsp.getSchoolCode());
				txnHisRes.setSchoolName(getSchoolList.getSchoolName());

			} else if (txnHistory.getFunctionCode().trim().toUpperCase().equals("WLP")) {
				txnHisRes.setBillId(txnHistory.getBillNo());
				txnHisRes.setBillNo(txnHistory.getBillCode());
				txnHisRes.setBillName(txnHistory.getBillName());
				txnHisRes.setDestCustNo(txnHistory.getDestCustNo());

			} else if (txnHistory.getFunctionCode().trim().toUpperCase().equals("RTP")) {

				txnHisRes.setPlateNo(txnHistory.getBillCode());
				txnHisRes.setPlateName(txnHistory.getBillName());
				txnHisRes.setVhcTypeName(txnHistory.getCardType());
				txnHisRes.setVhcBrand(txnHistory.getCompanyId());
				txnHisRes.setCc(txnHistory.getBillNumber());
				txnHisRes.setChassicNo(txnHistory.getBillNo());
				txnHisRes.setEngNo(txnHistory.getCardDes());
				txnHisRes.setModelNo(txnHistory.getBillDesc());
				txnHisRes.setFeeYear(txnHistory.getRemark());
				txnHisRes.setProvinceId(txnHistory.getProvinceId());
				txnHisRes.setPlateType(txnHistory.getCol_00());
				txnHisRes.setFineAmount(
						txnHistory.getCol_01() == null ? BigDecimal.ZERO : new BigDecimal(txnHistory.getCol_01()));

			} else if (txnHistory.getFunctionCode().trim().toUpperCase().equals("LTP")) {
				GetLandTaxInfo getLandTaxInfo = new GetLandTaxInfo();
				getLandTaxInfo = getLandTaxInfoRepo.getLandTaxInfo(txnHistory.getRefNo());

				txnHisRes.setLandDocumentId(getLandTaxInfo.getDocumentId());
				txnHisRes.setLandOwnerName(getLandTaxInfo.getOwnerName());
				txnHisRes.setVillageId(getLandTaxInfo.getVillageId());
				txnHisRes.setVillageName(getLandTaxInfo.getVillageName());
				txnHisRes.setCityId(getLandTaxInfo.getCityId());
				txnHisRes.setCityName(getLandTaxInfo.getCityName());
				txnHisRes.setProvinceId(getLandTaxInfo.getProId());
				txnHisRes.setProvinceName(getLandTaxInfo.getProName());
				txnHisRes.setLandMapNo(getLandTaxInfo.getMapNo());
				txnHisRes.setLandMapSeqNo(getLandTaxInfo.getSeqNo());
				txnHisRes.setLandSn(getLandTaxInfo.getSn());
				txnHisRes.setLandBarCode(getLandTaxInfo.getBarCode());
				txnHisRes.setTotalLandTax(getLandTaxInfo.getTotalTax());
				txnHisRes.setTotalLandFine(getLandTaxInfo.getTotalFine());
				txnHisRes.setLandTaxYear(getLandTaxInfo.getTaxYear());

				List<GetLandDetails> details = new ArrayList<>();
				details = getLandDetailsRepo.getLandDetails(getLandTaxInfo.getTrnRefNo(),
						getLandTaxInfo.getDocumentId());

				List<PayAbleTaxDetail> listPayAble = new ArrayList<>();

				if (details.size() > 0) {
					for (int i = 0; i < details.size(); i++) {
						PayAbleTaxDetail payAbleTaxDetail = new PayAbleTaxDetail();
						payAbleTaxDetail.setLandType(details.get(i).getLandType());
						payAbleTaxDetail.setLandArea(details.get(i).getLandArea());
						payAbleTaxDetail.setLandSubArea(details.get(i).getLandSubArea());
						payAbleTaxDetail.setLandCategory(details.get(i).getLandCategory());
						payAbleTaxDetail.setLandSubCategory(details.get(i).getLandSubCatogory());
						payAbleTaxDetail.setSurFace(details.get(i).getSurFace());
						payAbleTaxDetail.setTaxAmount(details.get(i).getTaxAmount());
						payAbleTaxDetail.setDescription(details.get(i).getDesc());
						payAbleTaxDetail.setTaxRate(details.get(i).getTaxRate());
						payAbleTaxDetail.setFineAmount(details.get(i).getFineAmount());
						payAbleTaxDetail.setFineNote(details.get(i).getFineNote());

						listPayAble.add(payAbleTaxDetail);
					}
				}

				txnHisRes.setLandTaxDetails(listPayAble);

			} else { // OTHER Payment
				txnHisRes.setBillNo(txnHistory.getBillNo());
				txnHisRes.setBillName(txnHistory.getBillName());

			}

			GetDestNameResV1 destName = new GetDestNameResV1();
			String proID = "";
			// System.out.println(txnHistory.getProvinceId());

			if (txnHisRes.getProvinceId().trim() == "" || txnHisRes.getProvinceId().trim().equals(null)
					|| StringUtils.isEmpty(txnHisRes.getProvinceId().trim())) {
				proID = "0";
			} else {
				proID = txnHisRes.getProvinceId();
			}

			if (txnHistory.getCompanyId().equals("ITMX")) {
				txnHisRes.setDestName(txnHistory.getBillDesc());
			} else {
				destName = destNameServiceV1.GetDestName(txnHistory.getFunctionCode().trim(),
						txnHistory.getCompanyId().trim(), proID, body.getLanguage().trim(),
						txnHisRes.getRefNo().trim());

			//	log.info("destName: {}", destName);

				txnHisRes.setDestName(destName.getDestName());
			}

			// final result
			result.add(txnHisRes);

		} catch (Exception e) {
			e.printStackTrace();
			throw new ServiceUnavailableException(body.getRequestId(), verifyByRefNo, "Service Unavailable",
					e.getMessage());
		}

		// final result
		return response.buildResponseEntity(verifyByRefNo, body.getRequestId(), result);
	}
}
