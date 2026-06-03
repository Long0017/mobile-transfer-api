package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class MsgHdr {
    @XmlElement(name = "MsgId", namespace = "urn:apac")
    private String msgHdId;

    @XmlElement(name = "CreDtTm", namespace = "urn:apac")
    private String creDtTm;
}
