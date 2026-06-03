package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class RtrTx {
    @XmlElement(name = "MsgHdr", namespace = "urn:apac")
    private MsgHdr msgHdr;

    @XmlElement(name = "RptOrErr", namespace = "urn:apac")
    private RptOrErr rptOrErr;

}
