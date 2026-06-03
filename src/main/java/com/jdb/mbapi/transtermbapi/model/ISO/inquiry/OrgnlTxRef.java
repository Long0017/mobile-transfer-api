package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;



@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class OrgnlTxRef {

    @XmlElement(name = "OrgnlInstrId", namespace = "urn:apac")
    private String orgnlInstrId;

    @XmlElement(name = "OrgnlEndToEndId", namespace = "urn:apac")
    private String orgnlEndToEndId;
}
