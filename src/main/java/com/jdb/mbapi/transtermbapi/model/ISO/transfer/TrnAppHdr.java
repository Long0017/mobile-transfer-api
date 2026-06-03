package com.jdb.mbapi.transtermbapi.model.ISO.transfer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class TrnAppHdr {

    @XmlElement(name = "Fr", namespace = "urn:apac")
    private TrnParty fr;

    @XmlElement(name = "To", namespace = "urn:apac")
    private TrnParty to;

    @XmlElement(name = "BizMsgIdr", namespace = "urn:apac")
    private String bizMsgIdr;

    @XmlElement(name = "MsgDefIdr", namespace = "urn:apac")
    private String msgDefIdr;

    @XmlElement(name = "CreDt", namespace = "urn:apac")
    private String creDt;

}
