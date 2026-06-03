package com.jdb.mbapi.transtermbapi.model.ISO.transfer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class TransactionInfoAndStatus {
    @XmlElement(name = "OrgnlInstrId", namespace = "urn:apac")
    private String originalInstructionId;

    @XmlElement(name = "OrgnlEndToEndId", namespace = "urn:apac")
    private String originalEndToEndId;

    @XmlElement(name = "OrgnlTxId", namespace = "urn:apac")
    private String originalTxId;

    @XmlElement(name = "TxSts", namespace = "urn:apac")
    private String txStatus;

    @XmlElement(name = "AccptncDtTm", namespace = "urn:apac")
    private String acceptanceDateTime;

    @XmlElement(name = "InstgAgt", namespace = "urn:apac")
    private Agent instgAgt;

    @XmlElement(name = "InstdAgt", namespace = "urn:apac")
    private Agent instdAgt;

    @XmlElement(name = "OrgnlTxRef", namespace = "urn:apac")
    private OriginalTransactionReference originalTxRef;

    @XmlElement(name = "RtrRsnInf", namespace = "urn:apac")
    private RtrRsnInf rtrRsnInf;


}
