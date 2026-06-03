package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;


@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class OrgnlGrpInf {

    @XmlElement(name = "OrgnlMsgId", namespace = "urn:apac")
    private String orgnlMsgId;

    @XmlElement(name = "OrgnlMsgNmId", namespace = "urn:apac")
    private String orgnlMsgNmId;

    @XmlElement(name = "OrgnlCreDtTm", namespace = "urn:apac")
    private String orgnlCreDtTm;
}
