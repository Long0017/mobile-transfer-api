package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class checkTx {
    @XmlElement(name = "Pmt", namespace = "urn:apac")
    private Pmt pmt;
}
