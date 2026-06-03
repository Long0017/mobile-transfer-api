package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data

public class AppHdr {

    @XmlElement(name = "Fr", namespace = "urn:apac")
    private Party fr;

    @XmlElement(name = "To", namespace = "urn:apac")
    private Party to;

    @XmlElement(name = "BizMsgIdr", namespace = "urn:apac")
    private String bizMsgIdr;

    @XmlElement(name = "MsgDefIdr", namespace = "urn:apac")
    private String msgDefIdr;

    @XmlElement(name = "CreDt", namespace = "urn:apac")
    private String creDt;

}







