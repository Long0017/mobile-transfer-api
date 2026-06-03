package com.jdb.mbapi.transtermbapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdb.mbapi.transtermbapi.domain.AccountList;
import com.jdb.mbapi.transtermbapi.domain.BankList;
import com.jdb.mbapi.transtermbapi.domain.TxnHistory;
import com.jdb.mbapi.transtermbapi.exception.InvalidInputException;
import com.jdb.mbapi.transtermbapi.exception.NotFoundException;
import com.jdb.mbapi.transtermbapi.exception.ServiceUnavailableException;
import com.jdb.mbapi.transtermbapi.exception.UnauthorizedException;
import com.jdb.mbapi.transtermbapi.model.accInfo.SourceAccountInfo;
import com.jdb.mbapi.transtermbapi.model.destInfo.DestInfo;
import com.jdb.mbapi.transtermbapi.model.req_res.*;
import com.jdb.mbapi.transtermbapi.repository.CheckDestRepository;
import com.jdb.mbapi.transtermbapi.repository.TxnHistoryRepository;
import com.jdb.mbapi.transtermbapi.service.*;
import com.jdb.mbapi.transtermbapi.util.fee.GetFeeRes;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyRes;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/getInfo")
@Validated
public class AccountController {

	@Autowired
	ObjectMapper jsonMapper; // JSON Mapper

	@Autowired
	private SecurityService securityService;

	@Autowired
	private LoggingService loggingService;

	@Autowired
	private Response response;

	@Autowired
	private BankListService bankListService;

	@Autowired
	private AccountListService accountListService;

	@Autowired
	private CheckDestRepository checkDestRepository;

	@Autowired
	private TxnHistoryRepository txnHistoryRepository;

	@Autowired
	private FeeService feeService;

	@Autowired
	LapnetService lapnetService;

	final String bankList = "bankList";

	@PostMapping("/bankList")
	public ResponseEntity<?> getBankList(@Valid @RequestBody BankListReq body) throws Exception {
		// verify token, signHash and data
		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), bankList, body);
		// if verify fail
		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), bankList, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());
		// end Security service verify data for request

		List<BankList> result = new ArrayList<>();

		try {
			
				result = bankListService.getBankList(body);
			

		} catch (NotFoundException e) {
			e.printStackTrace();
			throw new ServiceUnavailableException(body.getRequestId(), bankList, e.getMessage(), "");
		}

		// final result
		return response.buildResponseEntity(bankList, body.getRequestId(), result);
	}

	final String destAccount = "destAccount";

	@PostMapping("/destAccount")
	public ResponseEntity<?> getDestAccount(@Valid @RequestBody AccNoReq body) throws Exception {
		// verify token, signHash and data
		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), destAccount, body);
		// if verify fail
		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), destAccount, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());
		// end Security service verify data for request

		// Destination Account Info
		List<AccNoRes> result = new ArrayList<>();
		AccNoRes accNoRes = new AccNoRes();
		AccountList accountList = new AccountList();
		// set for default get rate
		accountList.setCurrency("0");
		List<AccountList> accountLists = new ArrayList<>();

		// Source Account Info
		List<SourceAccountInfo> sourceAccountInfos = new ArrayList<>();
		SourceAccountInfo sourceAccountInfo = new SourceAccountInfo();

		try {
			if (body.getDestBankCode().equals("JDB") || body.getDestBankCode() == "JDB") {
				// JDB bank P2P
				if (body.getTxnType().equals("P2P") || body.getTxnType() == "P2P") {
					try {
						// destination account
						accountLists = accountListService.getAccListByCust(destAccount, body);
						if (accountLists.size() == 0)
							throw new InvalidInputException(body.getRequestId(), destAccount,
									"Invalid Destination Account No", "");
					} catch (Exception e) {
						throw new InvalidInputException(body.getRequestId(), destAccount,
								"Invalid Destination Account No", "");
					}

				}
				// JDB bank TRANSFER
				else if (body.getTxnType().equals("TRF") || body.getTxnType() == "TRF") {
					DestInfo destInfo = new DestInfo();
					try {

						destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSourceCurrency(),
								body.getDestAccountNo(), "0");

						if (destInfo.getStatus().equals(0) || destInfo.getStatus().toString() == "0")
							throw new InvalidInputException(body.getRequestId(), destAccount, destInfo.getMessage(),
									"");
						// get data
						accountList.setAccountNo(destInfo.getAccountNo());
						accountList.setAccountName(destInfo.getAccountName());
						accountList.setCurrency(destInfo.getCurrency());
						accountList.setAccountType(destInfo.getAccountType());
						accountList.setCustNo(destInfo.getCustNo());
						accountLists.add(accountList);

					} catch (Exception e) {
						throw new InvalidInputException(body.getRequestId(), destAccount, e.getMessage(), "");
					}
				}
				// Not support
				else {
					try {
						throw new InvalidInputException(body.getRequestId(), destAccount, "Invalid Transaction type",
								"");
					} catch (Exception e) {
						throw new InvalidInputException(body.getRequestId(), destAccount, "Invalid Transaction type",
								"");
					}
				}
			}
			// Other bank
			else {

				if (body.getTxnType().equals("TRF") || body.getTxnType() == "TRF") {

					try {
						if (!body.getSourceCurrency().trim().toUpperCase().equals("LAK")) {
							throw new InvalidInputException(body.getRequestId(), destAccount,
									"Source currency not allow", "");
						}
					} catch (Exception e) {
						throw new InvalidInputException(body.getRequestId(), destAccount, "Source currency not allow",
								"");
					}
					DestInfo destInfoLapnet = new DestInfo();
					try {

						destInfoLapnet = lapnetService.getOtherBank(body);

						if (destInfoLapnet.getStatus().equals(0) || destInfoLapnet.getStatus().toString() == "0")
							throw new InvalidInputException(body.getRequestId(), destAccount,
									destInfoLapnet.getMessage(), "");

						// get data
						accountList.setAccountNo(destInfoLapnet.getAccountNo());
						accountList.setAccountName(destInfoLapnet.getAccountName());
						accountList.setCurrency(destInfoLapnet.getCurrency());
						accountList.setAccountType(destInfoLapnet.getAccountType());
						accountList.setCustNo("");
						accountLists.add(accountList);

					} catch (Exception e) {
						throw new InvalidInputException(body.getRequestId(), destAccount, destInfoLapnet.getMessage(),
								"");
					}
				}
// Not support
				else {
					try {
						throw new InvalidInputException(body.getRequestId(), destAccount, "Invalid Transaction type",
								"");
					} catch (Exception e) {
						throw new InvalidInputException(body.getRequestId(), destAccount, "Invalid Transaction type",
								"");
					}
				}
			}

			// Source Account Info by fee service
			GetFeeRes getFeeRes = new GetFeeRes();
			try {
				getFeeRes = feeService.getFee(body, accountList.getCurrency());
//                System.out.println(getFeeRes);
				if (!getFeeRes.getStatus())
					throw new InvalidInputException(body.getRequestId(), destAccount, getFeeRes.getMessage(), "");
				// set data source Account Info
				sourceAccountInfo.setExReferenceNo(body.getExReferenceNo());
				sourceAccountInfo.setSourceCustNo(getFeeRes.getCustNo());
				sourceAccountInfo.setTxnLimitPerDay(getFeeRes.getTxnLimitPerDay());
				sourceAccountInfo.setExchangeRate(getFeeRes.getExchangeRate());
				sourceAccountInfo.setFeeList(getFeeRes.getFeeList());
				// final data source Account Info
				sourceAccountInfos.add(sourceAccountInfo);
			} catch (InvalidInputException e) {
				throw new InvalidInputException(body.getRequestId(), destAccount, getFeeRes.getMessage(), "");
			}

			// Final Destination Account Info
			accNoRes.setDestAccountInfo(accountLists);
			accNoRes.setSourceAccountInfo(sourceAccountInfos);

		} catch (InvalidInputException e) {
			e.printStackTrace();
			throw new InvalidInputException(body.getRequestId(), destAccount, e.getMessage(), "");
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServiceUnavailableException(body.getRequestId(), destAccount, e.getMessage(), "");
		}

		// final result data
		result.add(accNoRes);

		// final result
		return response.buildResponseEntity(destAccount, body.getRequestId(), result);
	}

	final String destAccountP2p = "destAccountP2p";

	@PostMapping("/destAccountP2p")
	public ResponseEntity<?> getDestAccountP2p(@Valid @RequestBody AccNoReq body) throws Exception {
		// verify token, signHash and data
		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), destAccountP2p, body);
		// if verify fail
		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), destAccountP2p, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());
		// end Security service verify data for request

		// Destination Account Info
		List<AccNoRes> result = new ArrayList<>();
		AccNoRes accNoRes = new AccNoRes();
		AccountList accountList = new AccountList();
		List<AccountList> accountLists = new ArrayList<>();

		// Source Account Info
		List<SourceAccountInfo> sourceAccountInfos = new ArrayList<>();
		SourceAccountInfo sourceAccountInfo = new SourceAccountInfo();

		try {
			if (body.getDestBankCode().equals("JDB") || body.getDestBankCode() == "JDB") {
				// JDB bank P2P
				if (body.getTxnType().equals("P2P") || body.getTxnType() == "P2P") {
					DestInfo destInfo = new DestInfo();
					try {

						destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSourceCurrency(),
								body.getDestAccountNo(), "0");

						if (destInfo.getStatus().equals(0) || destInfo.getStatus().toString() == "0")
							throw new InvalidInputException(body.getRequestId(), destAccountP2p, destInfo.getMessage(),
									"");

						// get data
						accountList.setAccountNo(destInfo.getAccountNo());
						accountList.setAccountName(destInfo.getAccountName());
						accountList.setCurrency(destInfo.getCurrency());
						accountList.setAccountType(destInfo.getAccountType());
						accountList.setCustNo(destInfo.getCustNo());
						accountLists.add(accountList);

					} catch (Exception e) {
						throw new InvalidInputException(body.getRequestId(), destAccountP2p, destInfo.getMessage(), "");
					}
				}
				// Not support
				else {
					try {
						throw new InvalidInputException(body.getRequestId(), destAccountP2p, "Invalid Transaction type",
								"");
					} catch (Exception e) {
						throw new InvalidInputException(body.getRequestId(), destAccountP2p, "Invalid Transaction type",
								"");
					}
				}
			} else {
				try {
					throw new InvalidInputException(body.getRequestId(), destAccountP2p, "Invalid Bank Code", "");
				} catch (Exception e) {
					throw new InvalidInputException(body.getRequestId(), destAccountP2p, "Invalid Bank Code", "");
				}
			}

			// Source Account Info by fee service
			GetFeeRes getFeeRes = new GetFeeRes();
			try {
				getFeeRes = feeService.getFee(body, accountList.getCurrency());
				if (!getFeeRes.getStatus())
					throw new InvalidInputException(body.getRequestId(), destAccountP2p, getFeeRes.getMessage(), "");
				// set data source Account Info
				sourceAccountInfo.setExReferenceNo(body.getExReferenceNo());
				sourceAccountInfo.setSourceCustNo(getFeeRes.getCustNo());
				sourceAccountInfo.setTxnLimitPerDay(getFeeRes.getTxnLimitPerDay());
				sourceAccountInfo.setExchangeRate(getFeeRes.getExchangeRate());
				sourceAccountInfo.setFeeList(getFeeRes.getFeeList());
				// final data source Account Info
				sourceAccountInfos.add(sourceAccountInfo);
			} catch (Exception e) {
				throw new InvalidInputException(body.getRequestId(), destAccountP2p, getFeeRes.getMessage(), "");
			}

			// Final Destination Account Info
			accNoRes.setDestAccountInfo(accountLists);
			accNoRes.setSourceAccountInfo(sourceAccountInfos);

		} catch (NotFoundException e) {
			e.printStackTrace();
			throw new ServiceUnavailableException(body.getRequestId(), destAccountP2p, e.getMessage(), "");
		}

		// final result data
		result.add(accNoRes);

		// final result
		return response.buildResponseEntity(destAccountP2p, body.getRequestId(), result);
	}

	final String verifyByRefNo = "verifyByRefNo";

	@PostMapping("/verifyByRefNo")
	public ResponseEntity<?> getBankList(@Valid @RequestBody TxnHisReq body) throws Exception {
		// verify token, signHash and data
		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), verifyByRefNo, body);
		// if verify fail
		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), verifyByRefNo, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());
		// end Security service verify data for request

		TxnHistory txnHistory = new TxnHistory();

		List<TxnHisRes> result = new ArrayList<>();

		try {
			txnHistory = txnHistoryRepository.findTxnHisByRefNo(body.getRefNo());

			if (txnHistory == null)
				throw new NotFoundException(body.getRequestId(), verifyByRefNo, "Invalid referent No", "");

			TxnHisRes txnHisRes = new TxnHisRes();
			txnHisRes.setFunctionCode(txnHistory.getFunctionCode().toUpperCase());
			txnHisRes.setRefNo(txnHistory.getRefNo());
			txnHisRes.setExReferenceNo(txnHistory.getExReferenceNo());
			txnHisRes.setSourceCustNo(txnHistory.getSourceCustNo());
			txnHisRes.setSourceAccountNo(txnHistory.getSourceAccountNo());
			txnHisRes.setSourceAccountName(txnHistory.getSourceAccountName());
			txnHisRes.setSourceCurrency(txnHistory.getSourceCurrency());
			txnHisRes.setBillCurrency(txnHistory.getDestCurrency());
			txnHisRes.setTxnAmount(txnHistory.getTxnAmount());
			txnHisRes.setTxnLcyAmount(txnHistory.getTxnLcyAmount());
			txnHisRes.setFeeAmount(txnHistory.getFeeAmount());
			txnHisRes.setFeeLcyAmount(txnHistory.getFeeLcyAmount());
			txnHisRes.setMemo(txnHistory.getMemo());
			txnHisRes.setImgUrl(txnHistory.getImgUrl());
			txnHisRes.setTxnDateTime(txnHistory.getTxnDateTime());
			txnHisRes.setProvinceId("");
			txnHisRes.setBillCode(txnHistory.getCompanyId());

			// Transfer
			if (txnHistory.getFunctionCode().trim().toUpperCase().equals("TRF")) {
				if (txnHistory.getCompanyId().trim().toUpperCase().equals("JDB")) { // JDB Transfer
					txnHisRes.setDestCustNo(txnHistory.getDestCustNo());
					txnHisRes.setBillNo(txnHistory.getDestAccountNo());
					txnHisRes.setBillName(txnHistory.getDestAccountName());
				} else { // LAPNET Transfer
					txnHisRes.setBillNo(txnHistory.getBillNo());
					txnHisRes.setBillName(txnHistory.getBillName());
				}
			} else if (txnHistory.getFunctionCode().trim().toUpperCase().equals("QRP")) { // QRP Payment
				txnHisRes.setDestCustNo(txnHistory.getDestCustNo());
				txnHisRes.setBillNo(txnHistory.getDestAccountNo());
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

			} else { // OTHER Payment
				txnHisRes.setBillNo(txnHistory.getBillNo());
				txnHisRes.setBillName(txnHistory.getBillName());

			}

			// final result
			result.add(txnHisRes);

		} catch (NotFoundException e) {
			e.printStackTrace();
			throw new NotFoundException(body.getRequestId(), verifyByRefNo, e.getMessage(), "");
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServiceUnavailableException(body.getRequestId(), verifyByRefNo, e.getMessage(), "");
		}

		// final result
		return response.buildResponseEntity(verifyByRefNo, body.getRequestId(), result);
	}
}
