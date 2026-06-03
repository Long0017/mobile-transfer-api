package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class Pmt {

    @XmlElement(name = "MsgId", namespace = "urn:apac")
    private String msgId;


    @XmlElement(name = "Sts", namespace = "urn:apac")
    private Sts sts;


    @XmlElement(name = "IntrBkSttlmAmt", namespace = "urn:apac")
    private IntrBkSttlmAmt intrBkSttlmAmt;

    @XmlElement(name = "TxId", namespace = "urn:apac")
    private String txId;

    @XmlElement(name = "IntrBkSttlmDt", namespace = "urn:apac")
    private String intrBkSttlmDt;


    @XmlElement(name = "EndToEndId", namespace = "urn:apac")
    private String endToEndId;

}
