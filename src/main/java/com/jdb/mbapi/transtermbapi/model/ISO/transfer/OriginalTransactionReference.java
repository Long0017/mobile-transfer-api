package com.jdb.mbapi.transtermbapi.model.ISO.transfer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class OriginalTransactionReference {

    @XmlElement(name = "IntrBkSttlmAmt", namespace = "urn:apac")
    private TrnAmount intrBkSttlmAmt;

    @XmlElement(name = "IntrBkSttlmDt", namespace = "urn:apac")
    private String intrBkSttlmDt;

}
