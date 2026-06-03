package com.jdb.mbapi.transtermbapi.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.deser.FromXmlParser;
import com.jdb.mbapi.transtermbapi.model.v2.RecordTdTopUp;
import com.jdb.mbapi.transtermbapi.model.v2.TopupTD.CreateTDTopupResponse;
import com.jdb.mbapi.transtermbapi.model.v2.TopupTD.ErrorItem;
import com.jdb.mbapi.transtermbapi.model.v2.TopupTD.SoapEnvelopeResponse;
import com.jdb.mbapi.transtermbapi.model.v2.TopupTD.Warning;
import com.jdb.mbapi.transtermbapi.model.v2.transfer.TxnReqV2;
import com.jdb.mbapi.transtermbapi.repository.CreateTopUpTDRepo;
import com.jdb.mbapi.transtermbapi.util.fcubs.TransferRes;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.StringReader;
import java.math.BigDecimal;

@Service
public class TopupTDService {
    @Value("${tdTopup.SOURCE}")
    String source;
    @Value("${tdTopup.UBSCOMP}")
    String ubscomp;
    @Value("${tdTopup.USERID}")
    String userId;
    @Value("${tdTopup.SERVICE}")
    String service;
    @Value("${tdTopup.OPERATION}")
    String operation;
    @Value("${tdTopup.uri}")
    String uri;
    @Autowired
    private LoggingService loggingService;
    @Autowired
    CreateTopUpTDRepo tdRepo;
    private final WebClient.Builder webClientBuilder;
    public TopupTDService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public TransferRes callCreateTDTopup(String requestId,String destBranch,String destAcNo,String destCCY, String topupAmt,
                                                   String sourceBranch, String sourceAcNo, String sourceCCY){
        WebClient webClient = webClientBuilder.baseUrl(uri).build();

        String request = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:fcub="http://fcubs.ofss.com/service/FCUBSAccService">
                    <soapenv:Header/>
                    <soapenv:Body>
                        <fcub:CREATETDTOPUP_FSFS_REQ>
                            <fcub:FCUBS_HEADER>
                                <fcub:SOURCE>%s</fcub:SOURCE>
                                <fcub:UBSCOMP>%s</fcub:UBSCOMP>
                                <fcub:MSGID></fcub:MSGID>
                                <fcub:CORRELID></fcub:CORRELID>
                                <fcub:USERID>%s</fcub:USERID>
                                <fcub:ENTITY></fcub:ENTITY>
                                <fcub:BRANCH>%s</fcub:BRANCH>
                                <fcub:MODULEID></fcub:MODULEID>
                                <fcub:SERVICE>%s</fcub:SERVICE>
                                <fcub:OPERATION>%s</fcub:OPERATION>
                                <fcub:SOURCE_OPERATION></fcub:SOURCE_OPERATION>
                                <fcub:SOURCE_USERID></fcub:SOURCE_USERID>
                                <fcub:DESTINATION></fcub:DESTINATION>
                                <fcub:MULTITRIPID></fcub:MULTITRIPID>
                                <fcub:FUNCTIONID></fcub:FUNCTIONID>
                                <fcub:ACTION></fcub:ACTION>
                                <fcub:MSGSTAT></fcub:MSGSTAT>
                                <fcub:FINALREQ></fcub:FINALREQ>
                                <fcub:SNAPSHOTID></fcub:SNAPSHOTID>
                                <fcub:PASSWORD></fcub:PASSWORD>
                                <fcub:ADDL>
                                    <fcub:PARAM>
                                        <fcub:NAME></fcub:NAME>
                                        <fcub:VALUE></fcub:VALUE>
                                    </fcub:PARAM>
                                </fcub:ADDL>
                            </fcub:FCUBS_HEADER>
                            <fcub:FCUBS_BODY>
                                <fcub:Tdtopup-Detail-Full>
                                    <fcub:ACCOUNT_BRANCH>%s</fcub:ACCOUNT_BRANCH>
                                    <fcub:AC_NO>%s</fcub:AC_NO>
                                    <fcub:CCY>%s</fcub:CCY>
                                    <fcub:TOPUP_REF_NO></fcub:TOPUP_REF_NO>
                                    <fcub:TOPUP_AMT>%s</fcub:TOPUP_AMT>
                                    <fcub:VALUEDATE></fcub:VALUEDATE>
                                    <fcub:MATURITY_AMT></fcub:MATURITY_AMT>
                                    <fcub:INTEREST_RATE></fcub:INTEREST_RATE>
                                    <fcub:NARRATIVE></fcub:NARRATIVE>
                                    <fcub:ACC_DESC></fcub:ACC_DESC>
                                    <fcub:TOPUP_DATE></fcub:TOPUP_DATE>
                                    <fcub:TD_OPEN_DATE></fcub:TD_OPEN_DATE>
                                    <fcub:DAYS></fcub:DAYS>
                                    <fcub:MONTHS></fcub:MONTHS>
                                    <fcub:YEARS></fcub:YEARS>
                                    <fcub:MATDT></fcub:MATDT>
                                    <fcub:TDAMT_BEFORE_TOPUP></fcub:TDAMT_BEFORE_TOPUP>
                                    <fcub:TDAMT_AFTER_TOPUP></fcub:TDAMT_AFTER_TOPUP>
                                    <fcub:MATAMT_AFTER_TOPUP></fcub:MATAMT_AFTER_TOPUP>
                                    <fcub:INT_RATE_OPTION></fcub:INT_RATE_OPTION>
                                    <fcub:EXT_REFERENCE></fcub:EXT_REFERENCE>
                                    <fcub:CUSTOMER_NAME></fcub:CUSTOMER_NAME>
                                    <fcub:CUST_NO></fcub:CUST_NO>
                                    <fcub:REMITTER_NAME></fcub:REMITTER_NAME>
                                    <fcub:MAKER></fcub:MAKER>
                                    <fcub:MAKERSTAMP></fcub:MAKERSTAMP>
                                    <fcub:CHECKER></fcub:CHECKER>
                                    <fcub:CHECKERSTAMP></fcub:CHECKERSTAMP>
                                    <fcub:MODNO></fcub:MODNO>
                                    <fcub:TXNSTAT></fcub:TXNSTAT>
                                    <fcub:AUTHSTAT></fcub:AUTHSTAT>
                                    <fcub:Tdtopup-Payin>
                                        <fcub:FUND_OPT></fcub:FUND_OPT>
                                        <fcub:AMNT></fcub:AMNT>
                                        <fcub:OFFSET_BRN>%s</fcub:OFFSET_BRN>
                                        <fcub:OFFSET_ACCOUNT>%s</fcub:OFFSET_ACCOUNT>
                                        <fcub:PECENT>100</fcub:PECENT>
                                        <fcub:APPLIED_EXCHANGE_RATE></fcub:APPLIED_EXCHANGE_RATE>
                                        <fcub:ORIGINAL_EXCHANGE_RATE></fcub:ORIGINAL_EXCHANGE_RATE>
                                        <fcub:OFFSET_AMOUNT>%s</fcub:OFFSET_AMOUNT>
                                        <fcub:OFFSET_CCY>%s</fcub:OFFSET_CCY>
                                    </fcub:Tdtopup-Payin>
                                </fcub:Tdtopup-Detail-Full>
                            </fcub:FCUBS_BODY>
                        </fcub:CREATETDTOPUP_FSFS_REQ>
                    </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(source,ubscomp,userId,destBranch,service,operation,
                destBranch,destAcNo,destCCY,topupAmt,sourceBranch,sourceAcNo,topupAmt,sourceCCY);

        loggingService.logInfo(requestId, "TopUpTD", "TopUpTD Request", "", request);
        TransferRes transferRes = new TransferRes();
        CreateTDTopupResponse createResponse = new CreateTDTopupResponse();
        try {
            Mono<String> response = webClient.post()
                    .header("Content-Type", "text/xml;charset=UTF-8")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class);

            String responseXml = response.block();
            loggingService.logInfo(requestId, "TopUpTD", "TopUpTD Response", "", responseXml);

            // Unmarshal → Object
            XmlMapper xmlMapper = new XmlMapper();
            xmlMapper.configure(FromXmlParser.Feature.EMPTY_ELEMENT_AS_NULL, true);

            SoapEnvelopeResponse envelopeResponse = xmlMapper.readValue(responseXml, SoapEnvelopeResponse.class);

            createResponse = envelopeResponse.getBody().getCreateTDTopupResponse();

            if ("SUCCESS".equalsIgnoreCase(createResponse.getHeader().getMsgStat())) {
                transferRes.setStatus(true);
                transferRes.setMessage("SUCCESS");
                transferRes.setExtRefNo(createResponse.getBody().getDetailFull().getTopupRefNo());
                transferRes.setTrnRefNo(createResponse.getBody().getDetailFull().getTopupRefNo());
                transferRes.setBrn(createResponse.getBody().getDetailFull().getTdtopupPayin().getOffsetBranch());
                transferRes.setTxnBrn(createResponse.getBody().getDetailFull().getTdtopupPayin().getOffsetBranch());
                transferRes.setTxnAcc(createResponse.getBody().getDetailFull().getTdtopupPayin().getOffsetAccount());
                transferRes.setTxnCcy(createResponse.getBody().getDetailFull().getTdtopupPayin().getOffsetCurrency());
                transferRes.setTxnAmt(new BigDecimal(createResponse.getBody().getDetailFull().getTdtopupPayin().getOffsetAmount()));
                transferRes.setOffsetBrn(createResponse.getBody().getDetailFull().getAccountBranch());
                transferRes.setTxnCustNo(createResponse.getBody().getDetailFull().getCustNo());
                transferRes.setOffsetAccName(createResponse.getBody().getDetailFull().getCustomerName());
                transferRes.setOffsetAcc(createResponse.getBody().getDetailFull().getAcNo());
                transferRes.setOffsetCcy(createResponse.getBody().getDetailFull().getCcy());
                transferRes.setOffsetAmt(new BigDecimal(createResponse.getBody().getDetailFull().getTopupAmt()));
                transferRes.setLcyAmt(new BigDecimal(createResponse.getBody().getDetailFull().getTopupAmt()));
                transferRes.setChgAmt(BigDecimal.ZERO);
                transferRes.setLcyChgAmt(BigDecimal.ZERO);
                transferRes.setMakerStamp(createResponse.getBody().getDetailFull().getMakerStamp());
            } else {
                if (createResponse.getBody().getErrorResp() != null) {
                    StringBuilder err = new StringBuilder();
                    for (ErrorItem error : createResponse.getBody().getErrorResp().getErrors()) {
                        err.append(error.getDesc() + ", ");
                    }
                    err = new StringBuilder(err.substring(0, err.length() - 2));
                    transferRes.setStatus(false);
                    transferRes.setMessage(err.toString());
                }
            }

        }catch (Exception e) {
            e.printStackTrace();
            loggingService.logResError(requestId, "TopUpTD", String.valueOf(HttpStatus.SERVICE_UNAVAILABLE.value()), e.getMessage(), e.getMessage());

            transferRes.setStatus(false);
            transferRes.setMessage("Service Unavailable");
        }
        return transferRes;
    }

    @Async
    public void recordTopUpTD(TransferRes transferRes, TxnReqV2 t){
        RecordTdTopUp r = new RecordTdTopUp();
        try {

            r.setMakerStamp(transferRes.getMakerStamp());
            r.setTitle("CREATE");
            r.setProductCode(transferRes.getProductCode());
            r.setChgComp(transferRes.getChgComp());

            r.setRequestId(t.getRequestId());
            r.setExtRefNo(transferRes.getExtRefNo());
            r.setTrnRefNo(transferRes.getTrnRefNo());

            r.setBrn(transferRes.getBrn());
            r.setTxnBrn(transferRes.getTxnBrn());
            r.setTxnCustNo(transferRes.getTxnCustNo());
            r.setTxnAccName(transferRes.getTxnAccName());
            r.setTxnAcc(transferRes.getTxnAcc());
            r.setTxnCcy(transferRes.getTxnCcy());
            r.setTxnAmt(transferRes.getTxnAmt());
            r.setOffsetBrn(transferRes.getOffsetBrn());
            r.setOffsetCustNo(transferRes.getOffsetCustNo());
            r.setOffsetAccName(transferRes.getOffsetAccName());
            r.setOffsetAcc(transferRes.getOffsetAcc());
            r.setOffsetCcy(transferRes.getOffsetCcy());
            r.setOffsetAmt(transferRes.getOffsetAmt());
            r.setLcyAmt(transferRes.getLcyAmt());
            r.setFeeAmt(transferRes.getChgAmt());
            r.setFeeLcyAmt(transferRes.getLcyChgAmt());
            r.setXRate(transferRes.getXRate());
            r.setLcyXrate(transferRes.getLcyXrate());
            r.setCompanyId("JDB");
            r.setBillCode("");
            r.setBillNo("");
            r.setBillName("");
            r.setBillDesc("");
            r.setProvinceId("");
            r.setNarrative("TOPUP TD: From|"+t.getSource().getDisplayName()+"|TO|"+t.getDestination().getDisplayName()+"|"+t.getPurpose()+"|"+transferRes.getMakerStamp());
            r.setMemo(t.getPurpose());
            r.setImgUrl(t.getImgUrl());
            r.setRemark("");
            r.setFunctionCode(t.getType());

            loggingService.logInfo(t.getRequestId(), "TopUpTD", "Record TopUp TD", "Record Create Topup TD", r);
            tdRepo.saveAndFlush(r);

        }catch (Exception e) {
            e.printStackTrace();
            loggingService.logError(transferRes.getTrnRefNo(), "TopUpTD", "Record TopUp TD Error - "+e.getMessage(), "data transferReq : " + t.toString() + "data transferRes : " + transferRes,e.getMessage());
        }

    }

}
