package com.jdb.mbapi.transtermbapi.controller.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdb.mbapi.transtermbapi.cach.CheckTransferRequest;
import com.jdb.mbapi.transtermbapi.cach.TransferCachService;
import com.jdb.mbapi.transtermbapi.controller.Response;
import com.jdb.mbapi.transtermbapi.domain.BankList;
import com.jdb.mbapi.transtermbapi.exception.ServiceUnavailableException;
import com.jdb.mbapi.transtermbapi.exception.UnauthorizedException;
import com.jdb.mbapi.transtermbapi.model.destInfo.v1.DestInfoV1;
import com.jdb.mbapi.transtermbapi.model.lapnet.LapnetCreateTxn;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.AccNoReqV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.TxnReqV1;
import com.jdb.mbapi.transtermbapi.model.req_res.v1.TxnResV1;
import com.jdb.mbapi.transtermbapi.repository.v1.CheckDestRepositoryV1;
import com.jdb.mbapi.transtermbapi.service.BankListService;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import com.jdb.mbapi.transtermbapi.service.SecurityService;
import com.jdb.mbapi.transtermbapi.service.noti.TelegramMessageService;
import com.jdb.mbapi.transtermbapi.service.v1.JdbTransferServiceV1;
import com.jdb.mbapi.transtermbapi.service.v1.LapnetServiceV1;
import com.jdb.mbapi.transtermbapi.util.fcubs.RevertReq;
import com.jdb.mbapi.transtermbapi.util.fcubs.RevertRes;
import com.jdb.mbapi.transtermbapi.util.fcubs.TransferRes;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyRes;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@CrossOrigin(origins = "*")
@RestController
@Validated
@RequestMapping("/v1")
@Slf4j
public class TransferControllerV1 {
	@Value("${log.debug}")
	Boolean debug;
	@Value("${spring.profiles.active}")
	String profiles;

	@Value("${flexcube.params.tfr.body_prd}")
	String tfrProductCode;

	@Autowired
	ObjectMapper jsonMapper; // JSON Mapper

	@Autowired
	private SecurityService securityService;

	@Autowired
	private LoggingService loggingService;

	@Autowired
	private Response response;

	@Autowired
	private JdbTransferServiceV1 jdbTransferService;

	@Autowired
	private CheckDestRepositoryV1 checkDestRepository;

	@Autowired
	LapnetServiceV1 lapnetService;

	@Autowired
	private BankListService bankListService;

	@Autowired
	TransferCachService transferCachService;

	@Autowired
	TelegramMessageService telegramMessageService;

	final String transferFunc = "transfer";

	@PostMapping("/transfer")
	public ResponseEntity<?> createTransaction(@Valid @RequestBody TxnReqV1 body) throws Exception {
		//log.info(body.toString());

		loggingService.logDebug(body.getRequestId(), transferFunc, "transfer", "Request", body);

	
		// verify token, signHash and data
		SecVerifyRes secVerifyRes = securityService.verifyData(body.getRequestId(), transferFunc, body);
	
		if (!secVerifyRes.getSuccess())
			throw new UnauthorizedException(body.getRequestId(), transferFunc, secVerifyRes.getMessages(),
					"Data request : " + body + ", Error : " + secVerifyRes.getMessages());
	
		CheckTransferRequest chkTrnReq = transferCachService.FindInfoByRequestId(body.getRequestId());
		
		if (Objects.nonNull(chkTrnReq) || chkTrnReq != null) {
			loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.BAD_REQUEST.value()), "Duplicated request id", body.toString());

			return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, "Duplicated Request Id");
		}
		// store to cache
		// use to check duplicate request id from mobile
		CheckTransferRequest q = new CheckTransferRequest();
		q.setRequestId(body.getRequestId());
		q.setTxnType(body.getTxnType());
		q.setSourceCustNo(body.getSourceCustNo());
		q.setSourceAccountNo(body.getSourceAccountNo());
		q.setSourceAccountName(body.getSourceAccountName());
		q.setSourceCurrency(body.getSourceCurrency());
		q.setExReferenceNo(body.getExReferenceNo());
		q.setDestBankCode(body.getDestBankCode());
		q.setDestCustNo(body.getDestCustNo());
		q.setDestAccountNo(body.getDestAccountNo());
		q.setDestAccountName(body.getDestAccountName());
		q.setDestCurrency(body.getDestCurrency());
		q.setTxnAmount(body.getTxnAmount());
		q.setFeeAmount(body.getFeeAmount());
		q.setMemo(body.getMemo());
		q.setImgUrl(body.getImgUrl());

		transferCachService.SaveTransferRequest(q);

		List<TxnResV1> result = new ArrayList<>();
		TxnResV1 txnRes = new TxnResV1();
		TransferRes transferRes = new TransferRes();
		BankList bankList = new BankList();

		
		if (body.getLanguage().equals("EN")) {
			bankList = bankListService.getBankByBankCode(body.getRequestId(), body.getDestBankCode());
		}
		else if (body.getLanguage().equals("LA")) {
			bankList = bankListService.getBankByBankCodeLA(body.getRequestId(), body.getDestBankCode());
		}
		else if (body.getLanguage().equals("TH")) {
			bankList = bankListService.getBankByBankCodeTH(body.getRequestId(), body.getDestBankCode());
		}
		else if (body.getLanguage().equals("CN")) {
			bankList = bankListService.getBankByBankCodeCN(body.getRequestId(), body.getDestBankCode());
		}
		else if (body.getLanguage().equals("RU")) {
			bankList = bankListService.getBankByBankCodeRU(body.getRequestId(), body.getDestBankCode());
		}else{
			bankList = bankListService.getBankByBankCode(body.getRequestId(), body.getDestBankCode());
		}
		

		// Create transaction on jdb
		if (body.getDestBankCode().equals("JDB") || body.getDestBankCode() == "JDB") {

			// check before policy transfer
			DestInfoV1 destInfo = new DestInfoV1();
			try {
			
				destInfo = checkDestRepository.getDestAcc(body.getRequestId(), body.getSourceCurrency(),
						body.getDestAccountNo(), body.getDestCurrency(), body.getLanguage(), tfrProductCode);
			
				//log.info(destInfo.toString());

				if (destInfo.getStatus() < 1) {
					return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc,
							destInfo.getMessage());
				}
				// throw new InvalidInputException(body.getRequestId(), transferFunc,
				// destInfo.getMessage(), "");

			} catch (Exception e) {
				e.printStackTrace();
				loggingService.logResError(body.getRequestId(), transferFunc,
						String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());

				throw new ServiceUnavailableException(body.getRequestId(), transferFunc, "Service Unavailable",
						e.getMessage());
			}

			try {
			
				transferRes = jdbTransferService.jdbCreateTxn(transferFunc, body);
				
				// Create transaction error
				if (!transferRes.getStatus()) {

					// ------noti to telegram group
					if (!transferRes.getMessage().equals("Error in posting Accounting Entries")) {

						try {

                            telegramMessageService.SendTelegramMessage(body.getRequestId(),body.getExReferenceNo(),"JDB",body.getDestBankCode(),body,transferRes);
						} catch (Exception e) {
							e.printStackTrace();
						}

					}

					return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc,
							transferRes.getMessage());
				}

			} catch (Exception e) {
				e.printStackTrace();
				loggingService.logResError(body.getRequestId(), transferFunc,
						String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());
				throw new ServiceUnavailableException(body.getRequestId(), transferFunc, "Service Unavailable",
						e.getMessage());
			}

			// create transaction success
			txnRes.setExReferenceNo(transferRes.getExtRefNo());
			txnRes.setRefNo(transferRes.getTrnRefNo());
			txnRes.setSourceCustNo(transferRes.getTxnCustNo());
			txnRes.setSourceAccountNo(transferRes.getTxnAcc());
			txnRes.setSourceAccountName(transferRes.getTxnAccName());
			txnRes.setSourceCurrency(transferRes.getTxnCcy());
			txnRes.setDestBankCode(body.getDestBankCode());
			txnRes.setDestBankName(bankList.getBankFullName());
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

//			if (!body.getSourceCurrency().trim().toUpperCase().equals("LAK")) {
//
//				return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc,
//						"Source currency not allow");
//			}

			// call to check dest account info
			try {
				AccNoReqV1 accNoReq = new AccNoReqV1();
				accNoReq.setRequestId(body.getRequestId());
				accNoReq.setTxnType(body.getTxnType());
				accNoReq.setSourceCustNo(body.getSourceCustNo());
				accNoReq.setSourceAccountNo(body.getSourceAccountNo());
				accNoReq.setSourceCurrency(body.getSourceCurrency());
				accNoReq.setDestBankCode(body.getDestBankCode());
				accNoReq.setDestAccountNo(body.getDestAccountNo());
				accNoReq.setExReferenceNo(body.getExReferenceNo());
				accNoReq.setLanguage(body.getLanguage().trim());

				
				DestInfoV1 destInfoLapnet = lapnetService.getOtherBank(accNoReq);

			

				if (destInfoLapnet.getStatus().equals(0) || destInfoLapnet.getStatus().toString() == "0") {
				
					return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, "Invalid Destination Account No");
				}

			} catch (Exception e) {
				e.printStackTrace();
				loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());

				throw new ServiceUnavailableException(body.getRequestId(), transferFunc, "Service Unavailable", e.getMessage());
			}

			// core banking create transaction
			try {
			
				transferRes = jdbTransferService.jdbCreateTxn(transferFunc, body);
				

				if (!transferRes.getStatus()) {
					// ------noti to telegram group

					if (!transferRes.getMessage().equals("Error in posting Accounting Entries")) {
						try {
                            telegramMessageService.SendTelegramMessage(body.getRequestId(),body.getExReferenceNo(),"JDB",body.getDestBankCode(),body,transferRes);
						} catch (Exception e) {
							e.printStackTrace();
						}
					}


					return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc,
							transferRes.getMessage());
				}

			} catch (Exception e) {
				e.printStackTrace();

				loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());

				throw new ServiceUnavailableException(body.getRequestId(), transferFunc, "Service Unavailable", e.getMessage());
			}

			// create transaction on lapnet
			try {

				loggingService.logInfo(body.getRequestId(), transferFunc, "Lapnet Request", "", body);

				
				LapnetCreateTxn lapnetCreateTxn = lapnetService.postLapNetCreateTxn(body);

			//	System.out.println(lapnetCreateTxn);

				// transfer Lapnet fail
				if (!lapnetCreateTxn.getStatus()) {

					loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.BAD_REQUEST.value()), lapnetCreateTxn.getMessage(), lapnetCreateTxn.toString());

					// and Shouldrevert = 1
					if (lapnetCreateTxn.getShouldrevert()) {
						// revert transaction
						RevertReq revertReq = new RevertReq();
						revertReq.setExtRefNo(transferRes.getExtRefNo());
						revertReq.setTrnRefNo(transferRes.getTrnRefNo());
						revertReq.setRequestId(body.getRequestId());
						revertReq.setBillNo("");
						revertReq.setRemark("");
						revertReq.setCompanyId(body.getDestBankCode());

						RevertRes revertRes = jdbTransferService.revertTxn(body.getRequestId(), transferFunc, revertReq);

					//	System.out.println(revertRes);

						return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, "Error and Reverse Money");

					}
					// Not Revert
					else {
						loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.BAD_REQUEST.value()), lapnetCreateTxn.toString(), lapnetCreateTxn.toString());

						return response.buildErrorResponseEntity(body.getRequestId(), HttpStatus.BAD_REQUEST, transferFunc, "Destination Error");
					}
				} else {
					// create transaction success
					txnRes.setExReferenceNo(transferRes.getExtRefNo());
					txnRes.setRefNo(transferRes.getTrnRefNo());
					txnRes.setSourceCustNo(transferRes.getTxnCustNo());
					txnRes.setSourceAccountNo(transferRes.getTxnAcc());
					txnRes.setSourceAccountName(transferRes.getTxnAccName());
					txnRes.setSourceCurrency(transferRes.getTxnCcy());
					txnRes.setDestBankCode(body.getDestBankCode());
					txnRes.setDestBankName(bankList.getBankFullName());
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

			} catch (Exception e) {
				e.printStackTrace();
				loggingService.logResError(body.getRequestId(), transferFunc, String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());
				throw new ServiceUnavailableException(body.getRequestId(), transferFunc, "Service Unavailable", e.getMessage());
			}
		}

	
		return response.buildResponseEntity(transferFunc, body.getRequestId(), result);
	}
}
