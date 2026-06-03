package com.jdb.mbapi.transtermbapi.service.v1;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.AccNoReqV1;
import com.jdb.mbapi.transtermbapi.model.v2.feeAndRate.FeesRateReq;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import com.jdb.mbapi.transtermbapi.util.fee.GetFeeReq;
import com.jdb.mbapi.transtermbapi.util.fee.V1.FeeUtilV1;
import com.jdb.mbapi.transtermbapi.util.fee.V1.GetFeeReqNewV1;
import com.jdb.mbapi.transtermbapi.util.fee.V1.GetFeeResNewV1;
import com.jdb.mbapi.transtermbapi.util.fee.V1.GetFeeResV1;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class FeeServiceV1 {

	@Value("${flexcube.params.tfr.body_prd}")
	String tfrProductCode;

	@Value("${flexcube.params.p2p.body_prd}")
	String ptpProductCode;

	@Value("${flexcube.params.lapnet.body_prd}")
	String lapProductCode;

	@Autowired
	private LoggingService loggingService;

	@Autowired
	private FeeUtilV1 feeUtil;

	public GetFeeResV1 getFee(AccNoReqV1 accNoReq, String destCcy) {
		GetFeeResV1 getFeeRes = new GetFeeResV1();
		try {
			GetFeeReq getFeeReq = new GetFeeReq();
			if (accNoReq.getTxnType().trim() == "P2P" || accNoReq.getTxnType().trim().equals("P2P")) {
				getFeeReq.setProCode(ptpProductCode);
			} else {
				if (accNoReq.getDestBankCode().toUpperCase().trim() == "JDB" || accNoReq.getDestBankCode().toUpperCase().equals("JDB")) {
					getFeeReq.setProCode(tfrProductCode);
				} else {
					getFeeReq.setProCode(lapProductCode);
				}
			}
			getFeeReq.setRequestId(accNoReq.getRequestId());
			getFeeReq.setCustNo(accNoReq.getSourceCustNo());
			//getFeeReq.setCustNo("0");
			getFeeReq.setAccNo(accNoReq.getSourceAccountNo());
			getFeeReq.setCcy(accNoReq.getSourceCurrency());
			getFeeReq.setDestCcy(destCcy.equals("LAK")?destCcy:"0");


			//System.out.println(getFeeReq);

			loggingService.logDebug(accNoReq.getRequestId(), "GetFee", "Get Fee", "Request", getFeeReq);

			getFeeRes = feeUtil.callGetFee(getFeeReq);

			loggingService.logDebug(accNoReq.getRequestId(), "GetFee", "Get Fee", "Response", getFeeRes);


		} catch (Exception e) {
			e.printStackTrace();
			getFeeRes.setStatus(false);
			getFeeRes.setMessage("SERVICE UNAVAILABLE");
			loggingService.logError(accNoReq.getRequestId(), "GetFeeListService", "SERVICE UNAVAILABLE, get fee FAIL",
					e.getMessage(), "");
		}
		return getFeeRes;
	}

	public GetFeeResNewV1 getFeeNewV1(FeesRateReq req) {
		GetFeeResNewV1 getFeeRes = new GetFeeResNewV1();
		try {
			GetFeeReqNewV1 getFeeReq = new GetFeeReqNewV1();
			if (req.getType().trim() == "P2P" || req.getType().trim().equals("P2P")) {
				getFeeReq.setProCode(ptpProductCode);
			} else {
				if (req.getDestination().getBankCode().toUpperCase().trim() == "JDB" || req.getDestination().getBankCode().toUpperCase().equals("JDB")) {
					getFeeReq.setProCode(tfrProductCode);
				} else {
					getFeeReq.setProCode(lapProductCode);
				}
			}
			getFeeReq.setRequestId(req.getRequestId());
			getFeeReq.setCustNo(req.getSource().getCif());
			//getFeeReq.setCustNo("0");
			getFeeReq.setAccNo(req.getSource().getNumber());
			getFeeReq.setCcy(req.getSource().getCurrency());
//			getFeeReq.setDestCcy(req.getDestination().getCurrency().equals("LAK")?req.getDestination().getCurrency():"0");
			getFeeReq.setDestCcy("0");


			//System.out.println(getFeeReq);
//			log.info("getFeeReq: {}",getFeeReq);
			loggingService.logDebug(req.getRequestId(), "GetFee", "Get Fee", "Request", getFeeReq);
			getFeeRes = feeUtil.callGetFeeV1(getFeeReq);
//			log.info("getFeeReq: {}",getFeeRes);
			loggingService.logDebug(req.getRequestId(), "GetFee", "Get Fee", "Response", getFeeRes);


		} catch (Exception e) {
			e.printStackTrace();
			getFeeRes.setStatus(false);
			getFeeRes.setMessage("FAILED TO GET FEE AND RATE");
			loggingService.logError(req.getRequestId(), "GetFeeListService", "SERVICE UNAVAILABLE, get fee FAIL",
					e.getMessage(), "");
		}
		return getFeeRes;
	}

}
