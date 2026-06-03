package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class TxRpt {
    @XmlElement(name = "PmtId", namespace = "urn:apac")
    private PmtId pmtId;

    @XmlElement(name = "TxOrErr", namespace = "urn:apac")
    private TxOrErr txOrErr;
}
