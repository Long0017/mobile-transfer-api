package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class TxOrErr {
    @XmlElement(name = "Tx", namespace = "urn:apac")
    private checkTx tx;

    @XmlElement(name = "BizErr", namespace = "urn:apac")
    private BizErr bizErr;
}
