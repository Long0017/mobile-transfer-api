package com.jdb.mbapi.transtermbapi.service.ISO;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdb.mbapi.transtermbapi.domain.v1.AccountListV1;
import com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction.CheckTransactionMessage;
import com.jdb.mbapi.transtermbapi.model.ISO.inquiry.Message;
import com.jdb.mbapi.transtermbapi.model.ISO.transfer.TransferResponse;
import com.jdb.mbapi.transtermbapi.model.destInfo.v1.DestInfoV1;
import com.jdb.mbapi.transtermbapi.model.lapnet.LapnetCreateTxn;
import com.jdb.mbapi.transtermbapi.model.v2.Account.AccNoReqV2;
import com.jdb.mbapi.transtermbapi.model.v2.transfer.TxnReqV2;
import com.jdb.mbapi.transtermbapi.repository.v1.AccountListRepositoryV1;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import com.jdb.mbapi.transtermbapi.service.noti.TelegramMessageService;
import com.jdb.mbapi.transtermbapi.util.fcubs.TransferRes;
import com.jdb.mbapi.transtermbapi.util.lapnet.LapnetUtilISO;
import com.jdb.mbapi.transtermbapi.util.lapnet.SignatureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class LapnetServiceISO {


    private final LoggingService loggingService;
    private final LapnetUtilISO lapnetUtil;
    private final SignatureUtil signUtil;
    private final ObjectMapper objectMapper;
    private final TelegramMessageService telegramMessageService;
    private final AccountListRepositoryV1 accountListRepositoryV1;
    private final FeeListConverter feeListConverter;

    private static final String GATEWAY_TIMEOUT = "GATEWAY_TIMEOUT";
    private static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";
    private static final String NO_RESPONSE_BODY = "NO_RESPONSE_BODY";


    public DestInfoV1 inquiry(AccNoReqV2 accNoReq) {
        DestInfoV1 destInfo = new DestInfoV1();
        try {
            AccountListV1 accountListV1 = accountListRepositoryV1.findAccByAccNo(accNoReq.getSource().getNumber());
            final String bizMsgId = signUtil.GenerateReference();
            final String creDate = signUtil.ISODateFormate();
            String xmlRequest = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "                    <Message xmlns=\"urn:apac\" xmlns:head=\"urn:iso:std:iso:20022:tech:xsd:head.001.001.01\" xmlns:p3=\"urn:prxy.003.002.01\">\n" +
                    "                    \t<AppHdr>\n" +
                    "                    \t\t<Fr>\n" +
                    "                    \t\t\t<FIId>\n" +
                    "                    \t\t\t\t<FinInstnId>\n" +
                    "                    \t\t\t\t\t<ClrSysMmbId>\n" +
                    "                    \t\t\t\t\t\t<MmbId>JDB</MmbId>\n" +
                    "                    \t\t\t\t\t</ClrSysMmbId>\n" +
                    "                    \t\t\t\t</FinInstnId>\n" +
                    "                    \t\t\t</FIId>\n" +
                    "                    \t\t</Fr>\n" +
                    "                    \t\t<To>\n" +
                    "                    \t\t\t<FIId>\n" +
                    "                    \t\t\t\t<FinInstnId>\n" +
                    "                    \t\t\t\t\t<ClrSysMmbId>\n" +
                    "                    \t\t\t\t\t\t<MmbId>"+accNoReq.getDestination().getBankCode()+"</MmbId>\n" +
                    "                    \t\t\t\t\t</ClrSysMmbId>\n" +
                    "                    \t\t\t\t</FinInstnId>\n" +
                    "                    \t\t\t</FIId>\n" +
                    "                    \t\t</To>\n" +
                    "                    \t\t<BizMsgIdr>"+bizMsgId+"</BizMsgIdr>\n" +
                    "                    \t\t<MsgDefIdr>prxy.003.002.01</MsgDefIdr>\n" +
                    "                    \t\t<CreDt>"+creDate+"</CreDt>\n" +
                    "                    \t</AppHdr>\n" +
                    "                    \t<PrxyLookUp>\n" +
                    "                    \t\t<GrpHdr>\n" +
                    "                    \t\t\t<MsgId>"+accNoReq.getExternalReference()+"</MsgId>\n" +
                    "                    \t\t\t<CreDtTm>"+creDate+"</CreDtTm>\n" +
                    "                    \t\t\t<MsgSndr>\n" +
                    "                    \t\t\t\t<Agt>\n" +
                    "                    \t\t\t\t\t<FinInstnId>\n" +
                    "                    \t\t\t\t\t\t<BICFI>JDB</BICFI>\n" +
                    "                    \t\t\t\t\t</FinInstnId>\n" +
                    "                    \t\t\t\t</Agt>\n" +
                    "                    \t\t\t</MsgSndr>\n" +
                    "                    \t\t</GrpHdr>\n" +
                    "                    \t\t<CdtTrfTxInf>\n" +
                    "                    \t\t\t<PmtId>\n" +
                    "                    \t\t\t\t<InstrId>"+accNoReq.getExternalReference()+"</InstrId>\n" +
                    "                    \t\t\t\t<EndToEndId>"+accNoReq.getExternalReference()+"</EndToEndId>\n" +
                    "                    \t\t\t</PmtId>\n" +
                    "                    \t\t\t<Dbtr>\n" +
                    "                    \t\t\t\t<Nm>"+accountListV1.getAccountName()+"</Nm>\n" +
                    "                    \t\t\t</Dbtr>\n" +
                    "                    \t\t\t<DbtrAcct>\n" +
                    "                    \t\t\t\t<Id>\n" +
                    "                    \t\t\t\t\t<Othr>\n" +
                    "                    \t\t\t\t\t\t<Id>"+accNoReq.getSource().getNumber()+"</Id>\n" +
                    "                    \t\t\t\t\t</Othr>\n" +
                    "                    \t\t\t\t</Id>\n" +
                    "                    \t\t\t</DbtrAcct>\n" +
                    "                    \t\t</CdtTrfTxInf>\n" +
                    "                    \t\t<LookUp>\n" +
                    "                    \t\t\t<Acct>\n" +
                    "                    \t\t\t\t<AcctId>"+accNoReq.getDestination().getNumber()+"</AcctId>\n" +
                    "                    \t\t\t</Acct>\n" +
                    "                    \t\t</LookUp>\n" +
                    "                    \t</PrxyLookUp>\n" +
                    "                    \t<SplmtryData>\n" +
                    "                    \t\t<Envlp>\n" +
                    "                    \t\t\t<AdditionalData>\n" +
                    "                    \t\t\t\t<FrmUsr>"+accNoReq.getSource().getCif()+"</FrmUsr>\n" +
                    "                    \t\t\t\t<FrmAccTyp>PERSONAL</FrmAccTyp>\n" +
                    "                    \t\t\t\t<ToTp>ACCOUNT</ToTp>\n" +
                    "                    \t\t\t</AdditionalData>\n" +
                    "                    \t\t</Envlp>\n" +
                    "                    \t</SplmtryData>\n" +
                    "                    </Message>";


//            String xmlBody = String.format(xmlRequest,
//                    accNoReq.getDestination().getBankCode(),//<MmbId>%s</MmbId>
//                    bizMsgId,//<BizMsgIdr>%s</BizMsgIdr>
//                    creDate,//<CreDt>%s</CreDt>
//                    accNoReq.getExternalReference(),//	<MsgId>%s</MsgId>
//                    creDate,//<CreDtTm>%s</CreDtTm>
//                    accNoReq.getExternalReference(),//<InstrId>%s</InstrId>
//                    accNoReq.getExternalReference(),//<EndToEndId>%s</EndToEndId>
//                    accountListV1.getAccountName(),//<Nm>%s</Nm>
//                    accNoReq.getSource().getNumber(),//<Id>%s</Id>
//                    accNoReq.getDestination().getNumber(),//<AcctId>%s</AcctId>
//                    accNoReq.getSource().getCif() //<FrmUsr>%s</FrmUsr>
//            );

            ResponseEntity<String> resp = lapnetUtil.inquiry(xmlRequest, accNoReq.getRequestId());

            if (resp.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
                destInfo.setStatus(0);
                destInfo.setMessage(GATEWAY_TIMEOUT);
                return destInfo;
            }
            if (resp.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
                destInfo.setStatus(0);
                destInfo.setMessage(INTERNAL_SERVER_ERROR);
                return destInfo;
            }
            if (resp.getBody() == null) {
                destInfo.setStatus(0);
                destInfo.setMessage(NO_RESPONSE_BODY);
                return destInfo;
            }

            Message message = signUtil.unmarshal(resp.getBody(), Message.class);

           // System.out.println(objectMapper.writeValueAsString(message));

            loggingService.logDebug(accNoReq.getExternalReference(), "inquiry", "Mapping the xml result to POJO model", "Response", objectMapper.writeValueAsString(message));

            if (!message.getPrxyLookUpRsp().getRgstRsp().getPrxRspSts().equals("OK")) {
                destInfo.setStatus(0);
                destInfo.setMessage(message.getPrxyLookUpRsp().getRgstRsp().getPrxRspSts());
                return destInfo;
            }
            destInfo.setStatus(1);
            destInfo.setMessage(message.getPrxyLookUpRsp().getRgstRsp().getPrxRspSts());
            destInfo.setAccountNo(message.getPrxyLookUpRsp().getRgstRsp().getRgstr().getAcct().getId().getOthr().getId());
            destInfo.setAccountName(message.getPrxyLookUpRsp().getRgstRsp().getRgstr().getDsplNm());
            destInfo.setCurrency(message.getPrxyLookUpRsp().getRgstRsp().getRgstr().getAcct().getCcy());
            destInfo.setFeeList(objectMapper.writeValueAsString(feeListConverter.convert(message.getPrxyLookUpRsp().getSplmtryData())));

            return destInfo;

        } catch (Exception e) {
            e.printStackTrace();
            destInfo.setStatus(0);
            destInfo.setMessage("Lapnet Service Unavailable");
            loggingService.logError(accNoReq.getRequestId(), "inquiry", "inquiry lmps account", "Response, error :" + e.getMessage(), new Object[]{});
            return destInfo;
        }

    }


    public LapnetCreateTxn postLapNetCreateTxnV2(TxnReqV2 txnReq, TransferRes transferRes) {
        LapnetCreateTxn lapnetCreateTxn = new LapnetCreateTxn();
        final String bizMsgId = signUtil.GenerateReference();
        final String creDate = signUtil.ISODateFormate();
        try {
            String xmlRequest = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<Message\n" +
                    "    xmlns=\"urn:apac\"\n" +
                    "    xmlns:ct=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.002.08\"\n" +
                    "    xmlns:head=\"urn:iso:std:iso:20022:tech:xsd:head.001.001.01\">\n" +
                    "    <AppHdr>\n" +
                    "        <Fr>\n" +
                    "            <FIId>\n" +
                    "                <FinInstnId>\n" +
                    "                    <ClrSysMmbId>\n" +
                    "                        <MmbId>JDB</MmbId>\n" +
                    "                    </ClrSysMmbId>\n" +
                    "                </FinInstnId>\n" +
                    "            </FIId>\n" +
                    "        </Fr>\n" +
                    "        <To>\n" +
                    "            <FIId>\n" +
                    "                <FinInstnId>\n" +
                    "                    <ClrSysMmbId>\n" +
                    "                        <MmbId>"+txnReq.getDestination().getBankCode()+"</MmbId>\n" +
                    "                    </ClrSysMmbId>\n" +
                    "                </FinInstnId>\n" +
                    "            </FIId>\n" +
                    "        </To>\n" +
                    "        <BizMsgIdr>"+bizMsgId+"</BizMsgIdr>\n" +
                    "        <MsgDefIdr>pacs.008.002.08</MsgDefIdr>\n" +
                    "        <CreDt>"+creDate+"</CreDt>\n" +
                    "    </AppHdr>\n" +
                    "    <CreditTransfer>\n" +
                    "        <FIToFICstmrCdtTrf>\n" +
                    "            <GrpHdr>\n" +
                    "                <MsgId>"+txnReq.getExternalReference()+"</MsgId>\n" +
                    "                <CreDtTm>"+creDate+"</CreDtTm>\n" +
                    "                <NbOfTxs>1</NbOfTxs>\n" +
                    "                <TtlIntrBkSttlmAmt Ccy=\""+txnReq.getAmount().getCurrency()+"\">"+txnReq.getAmount().getAmount()+"</TtlIntrBkSttlmAmt>\n" +
                    "                <IntrBkSttlmDt>"+transferRes.getMakerStamp()+"</IntrBkSttlmDt>\n" +
                    "                <SttlmInf>\n" +
                    "                    <SttlmMtd>CLRG</SttlmMtd>\n" +
                    "                    <ClrSys>\n" +
                    "                        <Cd>"+txnReq.getSource().getCurrency()+"</Cd>\n" +
                    "                    </ClrSys>\n" +
                    "                </SttlmInf>\n" +
                    "            </GrpHdr>\n" +
                    "            <CdtTrfTxInf>\n" +
                    "                <PmtId>\n" +
                    "                    <InstrId>"+txnReq.getExternalReference()+"</InstrId>\n" +
                    "                    <EndToEndId>"+txnReq.getExternalReference()+"</EndToEndId>\n" +
                    "                    <TxId>"+txnReq.getExternalReference()+"</TxId>\n" +
                    "                </PmtId>\n" +
                    "                <PmtTpInf>\n" +
                    "                    <SvcLvl>\n" +
                    "                        <Cd>SDVA</Cd>\n" +
                    "                    </SvcLvl>\n" +
                    "                    <CtgyPurp>\n" +
                    "                    \t<Prtry>P2PTransfer</Prtry>\n" +
                    "                    </CtgyPurp>\n" +
                    "                </PmtTpInf>\n" +
                    "                <IntrBkSttlmAmt Ccy=\""+txnReq.getAmount().getCurrency()+"\">"+txnReq.getAmount().getAmount()+"</IntrBkSttlmAmt>\n" +
                    "                <SttlmTmIndctn>\n" +
                    "                    <DbtDtTm>"+creDate+"</DbtDtTm>\n" +
                    "                </SttlmTmIndctn>\n" +
                    "                <ChrgBr>SLEV</ChrgBr>\n" +
                    "                <InstgAgt>\n" +
                    "                    <FinInstnId>\n" +
                    "                        <ClrSysMmbId>\n" +
                    "                            <MmbId>JDB</MmbId>\n" +
                    "                        </ClrSysMmbId>\n" +
                    "                    </FinInstnId>\n" +
                    "                </InstgAgt>\n" +
                    "                <InstdAgt>\n" +
                    "                    <FinInstnId>\n" +
                    "                        <ClrSysMmbId>\n" +
                    "                            <MmbId>"+txnReq.getDestination().getBankCode()+"</MmbId>\n" +
                    "                        </ClrSysMmbId>\n" +
                    "                    </FinInstnId>\n" +
                    "                </InstdAgt>\n" +
                    "                <Dbtr>\n" +
                    "                    <Nm>"+txnReq.getSource().getDisplayName()+"</Nm>\n" +
                    "                </Dbtr>\n" +
                    "                <DbtrAcct>\n" +
                    "                    <Id>\n" +
                    "                        <Othr>\n" +
                    "                            <Id>"+txnReq.getSource().getNumber()+"</Id>\n" +
                    "                        </Othr>\n" +
                    "                    </Id>\n" +
                    "                </DbtrAcct>\n" +
                    "                <DbtrAgt>\n" +
                    "                    <FinInstnId>\n" +
                    "                        <BICFI>JDB</BICFI>\n" +
                    "                    </FinInstnId>\n" +
                    "                </DbtrAgt>\n" +
                    "                <CdtrAgt>\n" +
                    "                    <FinInstnId>\n" +
                    "                        <BICFI>"+txnReq.getDestination().getBankCode()+"</BICFI>\n" +
                    "                    </FinInstnId>\n" +
                    "                </CdtrAgt>\n" +
                    "                <Cdtr>\n" +
                    "                    <Nm>"+txnReq.getDestination().getDisplayName()+"</Nm>\n" +
                    "                </Cdtr>\n" +
                    "                <CdtrAcct>\n" +
                    "                    <Id>\n" +
                    "                        <Othr>\n" +
                    "                            <Id>"+txnReq.getDestination().getNumber()+"</Id>\n" +
                    "                        </Othr>\n" +
                    "                    </Id>\n" +
                    "                </CdtrAcct>\n" +
                    "                <Purp>\n" +
                    "                    <Cd>"+txnReq.getPurpose()+"</Cd>\n" +
                    "                </Purp>\n" +
                    "            </CdtTrfTxInf>\n" +
                    "            <SplmtryData>\n" +
                    "                <Envlp>\n" +
                    "                    <AdditionalData>\n" +
                    "                        <FrmUsr>"+txnReq.getSource().getCif()+"</FrmUsr>\n" +
                    "                        <FrmAccTyp>PERSONAL</FrmAccTyp>\n" +
                    "                        <MchTp></MchTp>\n" +
                    "                        <FeeCcy>"+txnReq.getFee().getCurrency()+"</FeeCcy>\n" +
                    "                        <FeeAmt>"+txnReq.getFee().getAmount()+"</FeeAmt>\n" +
                    "                    </AdditionalData>\n" +
                    "                </Envlp>\n" +
                    "            </SplmtryData>\n" +
                    "        </FIToFICstmrCdtTrf>\n" +
                    "    </CreditTransfer>\n" +
                    "</Message>";



            ResponseEntity<String> resp = lapnetUtil.transfer(xmlRequest, txnReq.getExternalReference());

            if (resp.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
                LapnetCreateTxn lapnetGetTxn = getCreatTxn(txnReq, creDate);
                lapnetCreateTxn.setStatus(lapnetGetTxn.getStatus());
                lapnetCreateTxn.setShouldrevert(lapnetGetTxn.getShouldrevert());
                lapnetCreateTxn.setMessage(lapnetGetTxn.getMessage());
            }
            if (resp.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage(INTERNAL_SERVER_ERROR);
                return lapnetCreateTxn;
            }
            if (resp.getBody() == null) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage(NO_RESPONSE_BODY);
                return lapnetCreateTxn;
            }

            TransferResponse transferResponse = signUtil.unmarshal(resp.getBody(), TransferResponse.class);

            log.info("transferResponse: {}", objectMapper.writeValueAsString(transferResponse));

            loggingService.logDebug(txnReq.getExternalReference(), "lmpsTransfer", "Mapping the xml result of transfer to POJO model", "Response", objectMapper.writeValueAsString(transferResponse));



           // getCreatTxn(txnReq, creDate);



            String result = transferResponse.getPaymentStatusReport().getFiToFIPmtStsRpt().getTxInfo().getTxStatus().trim();

            if (result.equalsIgnoreCase("OK") || "ACTC".equalsIgnoreCase(result)) {
                lapnetCreateTxn.setStatus(true);
                lapnetCreateTxn.setMessage("SUCCESS");
            } else {

                try {
                    telegramMessageService.SendTelegramMessage(txnReq.getRequestId(), txnReq.getExternalReference(), txnReq.getSource().getBankCode(), txnReq.getDestination().getBankCode(), txnReq, transferResponse);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (transferResponse.getPaymentStatusReport().getFiToFIPmtStsRpt().getTxInfo().getRtrRsnInf() != null && (transferResponse.getPaymentStatusReport().getFiToFIPmtStsRpt().getTxInfo().getRtrRsnInf().getRsn().getCd().equals("RR01"))) {

                    lapnetCreateTxn.setStatus(false);
                    lapnetCreateTxn.setShouldrevert(true);
                    lapnetCreateTxn.setMessage(result);

                } else {
                    //todo: check the transaction if no should revert value
                    LapnetCreateTxn lapnetGetTxn = getCreatTxn(txnReq, creDate);
                    lapnetCreateTxn.setStatus(lapnetGetTxn.getStatus());
                    lapnetCreateTxn.setShouldrevert(lapnetGetTxn.getShouldrevert());
                    lapnetCreateTxn.setMessage(lapnetGetTxn.getMessage());
                }
            }
            return lapnetCreateTxn;

        } catch (Exception e) {
            e.printStackTrace();
            LapnetCreateTxn lapnetGetTxnEx = getCreatTxn(txnReq,creDate);

            lapnetCreateTxn.setStatus(lapnetGetTxnEx.getStatus());
            lapnetCreateTxn.setShouldrevert(lapnetGetTxnEx.getShouldrevert());
            lapnetCreateTxn.setMessage(lapnetGetTxnEx.getMessage());


            loggingService.logError(txnReq.getRequestId(), "postLapNetCreateTxn", "SERVICE UNAVAILABLE",
                    "Error :" + e.getMessage(), lapnetGetTxnEx);

            return lapnetCreateTxn;
        }

    }

    private LapnetCreateTxn getCreatTxn(TxnReqV2 txnReq,String dateTime) {
        LapnetCreateTxn lapnetCreateTxn = new LapnetCreateTxn();

        try {

            
            final String reference = signUtil.GenerateReference();
            final String creDate = signUtil.ISODateFormate();

            String lapnetGetTxnReq = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<Message\n" +
                    "    xmlns=\"urn:apac\"\n" +
                    "    xmlns:ct=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.002.08\"\n" +
                    "    xmlns:er=\"urn:iso:std:iso:20022:tech:xsd:admn.005.001.01\"\n" +
                    "    xmlns:fr=\"urn:iso:std:iso:20022:tech:xsd:admn.003.001.01\"\n" +
                    "    xmlns:gt=\"urn:iso:std:iso:20022:tech:xsd:camt.005.001.08\"\n" +
                    "    xmlns:head=\"urn:iso:std:iso:20022:tech:xsd:head.001.001.01\"\n" +
                    "    xmlns:mr=\"urn:iso:std:iso:20022:tech:xsd:admi.002.001.01\"\n" +
                    "    xmlns:p3=\"urn:prxy.003.002.01\"\n" +
                    "    xmlns:p4=\"urn:prxy.004.002.01\"\n" +
                    "    xmlns:ps=\"urn:iso:std:iso:20022:tech:xsd:pacs.002.002.10\"\n" +
                    "    xmlns:re=\"urn:iso:std:iso:20022:tech:xsd:admn.006.001.01\"\n" +
                    "    xmlns:rf=\"urn:iso:std:iso:20022:tech:xsd:admn.004.001.01\"\n" +
                    "    xmlns:rs=\"urn:iso:std:iso:20022:tech:xsd:admn.002.001.01\"\n" +
                    "    xmlns:rx=\"urn:iso:std:iso:20022:tech:xsd:camt.006.001.08\"\n" +
                    "    xmlns:sr=\"urn:iso:std:iso:20022:tech:xsd:admn.001.001.01\">\n" +
                    "    <AppHdr>\n" +
                    "        <Fr>\n" +
                    "            <FIId>\n" +
                    "                <FinInstnId>\n" +
                    "                    <ClrSysMmbId>\n" +
                    "                        <MmbId>JDB</MmbId>\n" +
                    "                    </ClrSysMmbId>\n" +
                    "                </FinInstnId>\n" +
                    "            </FIId>\n" +
                    "        </Fr>\n" +
                    "        <To>\n" +
                    "            <FIId>\n" +
                    "                <FinInstnId>\n" +
                    "                    <ClrSysMmbId>\n" +
                    "                        <MmbId>"+txnReq.getDestination().getBankCode()+"</MmbId>\n" +
                    "                    </ClrSysMmbId>\n" +
                    "                </FinInstnId>\n" +
                    "            </FIId>\n" +
                    "        </To>\n" +
                    "        <BizMsgIdr>"+reference+"</BizMsgIdr>\n" +
                    "        <MsgDefIdr>camt.005.001.08</MsgDefIdr>\n" +
                    "        <CreDt>"+creDate+"</CreDt>\n" +
                    "    </AppHdr>\n" +
                    "    <GetTran>\n" +
                    "        <GetTx>\n" +
                    "            <MsgHdr>\n" +
                    "                <MsgId>"+txnReq.getExternalReference()+"</MsgId>\n" +
                    "                <CreDtTm>"+creDate+"</CreDtTm>\n" +
                    "                <ReqTp>\n" +
                    "                    <Prtry>\n" +
                    "                        <Id>"+txnReq.getExternalReference()+"</Id>\n" +
                    "                    </Prtry>\n" +
                    "                </ReqTp>\n" +
                    "            </MsgHdr>\n" +
                    "            <TxQryDef>\n" +
                    "                <TxCrit>\n" +
                    "                    <NewCrit>\n" +
                    "                        <SchCrit>\n" +
                    "                            <PmtSch>\n" +
                    "                                <MsgId>"+txnReq.getExternalReference()+"</MsgId>\n" +
                    "                                <ReqdExctnDt>\n" +
                    "                                    <DtTmSch>\n" +
                    "                                        <DtTmRg>\n" +
                    "                                            <FrDtTm>"+dateTime+"</FrDtTm>\n" +
                    "                                            <ToDtTm>"+creDate+"</ToDtTm>\n" +
                    "                                        </DtTmRg>\n" +
                    "                                    </DtTmSch>\n" +
                    "                                </ReqdExctnDt>\n" +
                    "                                <PmtId>\n" +
                    "                                    <TxId>"+txnReq.getExternalReference()+"</TxId>\n" +
                    "                                </PmtId>\n" +
                    "                                <EndToEndId>"+txnReq.getExternalReference()+"</EndToEndId>\n" +
                    "                                <Pties>\n" +
                    "                                    <InstgAgt>\n" +
                    "                                        <FinInstnId>\n" +
                    "                                            <ClrSysMmbId>\n" +
                    "                                                <MmbId>JDB</MmbId>\n" +
                    "                                            </ClrSysMmbId>\n" +
                    "                                        </FinInstnId>\n" +
                    "                                    </InstgAgt>\n" +
                    "                                    <InstdAgt>\n" +
                    "                                        <FinInstnId>\n" +
                    "                                            <ClrSysMmbId>\n" +
                    "                                                <MmbId>"+txnReq.getDestination().getBankCode()+"</MmbId>\n" +
                    "                                            </ClrSysMmbId>\n" +
                    "                                        </FinInstnId>\n" +
                    "                                    </InstdAgt>\n" +
                    "                                    <Dbtr>\n" +
                    "                                        <Pty>\n" +
                    "                                            <Id>\n" +
                    "                                                <PrvtId>\n" +
                    "                                                    <Othr>\n" +
                    "                                                        <Id>"+txnReq.getSource().getNumber()+"</Id>\n" +
                    "                                                    </Othr>\n" +
                    "                                                </PrvtId>\n" +
                    "                                            </Id>\n" +
                    "                                        </Pty>\n" +
                    "                                    </Dbtr>\n" +
                    "                                    <DbtrAgt>\n" +
                    "                                        <FinInstnId>\n" +
                    "                                            <BICFI>JDB</BICFI>\n" +
                    "                                        </FinInstnId>\n" +
                    "                                    </DbtrAgt>\n" +
                    "                                    <CdtrAgt>\n" +
                    "                                        <FinInstnId>\n" +
                    "                                            <BICFI>"+txnReq.getDestination().getBankCode()+"</BICFI>\n" +
                    "                                        </FinInstnId>\n" +
                    "                                    </CdtrAgt>\n" +
                    "                                    <Cdtr>\n" +
                    "                                        <Pty>\n" +
                    "                                            <Id>\n" +
                    "                                                <PrvtId>\n" +
                    "                                                    <Othr>\n" +
                    "                                                        <Id>"+txnReq.getDestination().getNumber()+"</Id>\n" +
                    "                                                    </Othr>\n" +
                    "                                                </PrvtId>\n" +
                    "                                            </Id>\n" +
                    "                                        </Pty>\n" +
                    "                                    </Cdtr>\n" +
                    "                                </Pties>\n" +
                    "                            </PmtSch>\n" +
                    "                        </SchCrit>\n" +
                    "                    </NewCrit>\n" +
                    "                </TxCrit>\n" +
                    "            </TxQryDef>\n" +
                    "        </GetTx>\n" +
                    "    </GetTran>\n" +
                    "</Message>";


            ResponseEntity<String> getTxn = lapnetUtil.getTransaction(lapnetGetTxnReq, txnReq.getRequestId());

            if (getTxn.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
                lapnetCreateTxn.setStatus(false);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage(GATEWAY_TIMEOUT);
                return lapnetCreateTxn;
            }


            CheckTransactionMessage getTransactionRes = signUtil.unmarshal(getTxn.getBody(), CheckTransactionMessage.class);
            loggingService.logDebug(txnReq.getRequestId(), "getCreatTxn", "Response", "Mapping the xml result to POJO model", objectMapper.writeValueAsString(getTransactionRes));


            String result=null, err=null;
            if(Objects.nonNull(getTransactionRes.getRtrTran().getRtrTx().getRptOrErr().getBizRpt().getTxRpt().getTxOrErr().getTx())){
                result=getTransactionRes.getRtrTran().getRtrTx().getRptOrErr().getBizRpt().getTxRpt().getTxOrErr().getTx().getPmt().getSts().getCd().getPrtry();
                err = getTransactionRes.getRtrTran().getRtrTx().getRptOrErr().getBizRpt().getTxRpt().getTxOrErr().getTx().getPmt().getSts().getRsn().getPrtry();

            } else if(Objects.nonNull(getTransactionRes.getRtrTran().getRtrTx().getRptOrErr().getBizRpt().getTxRpt().getTxOrErr().getBizErr())){
                err = getTransactionRes.getRtrTran().getRtrTx().getRptOrErr().getBizRpt().getTxRpt().getTxOrErr().getBizErr().getErrDesc();
            }



            if (result!=null && (result.equalsIgnoreCase("OK") || result.equalsIgnoreCase("ACTC"))) {

                lapnetCreateTxn.setStatus(true);
                lapnetCreateTxn.setShouldrevert(false);
                lapnetCreateTxn.setMessage(result);
                return lapnetCreateTxn;

            }else {

                if (err != null && err.equalsIgnoreCase("RR01")) {
                    lapnetCreateTxn.setStatus(false);
                    lapnetCreateTxn.setShouldrevert(true);
                    lapnetCreateTxn.setMessage(err);
                    return lapnetCreateTxn;

                }else{
                    lapnetCreateTxn.setStatus(false);
                    lapnetCreateTxn.setShouldrevert(false);
                    lapnetCreateTxn.setMessage(err);
                    return lapnetCreateTxn;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            lapnetCreateTxn.setStatus(false);
            lapnetCreateTxn.setShouldrevert(false);
            lapnetCreateTxn.setMessage(e.getMessage());
            loggingService.logError(txnReq.getRequestId(), "getCreatTxn", "GET TRANSACTION  FAIL", "Response Error :" + e.getMessage(), new Object[]{});
            return lapnetCreateTxn;
        }

    }


}
