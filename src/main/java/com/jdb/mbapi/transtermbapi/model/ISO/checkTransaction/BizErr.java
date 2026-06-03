package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class BizErr {
    @XmlElement(name = "Err", namespace = "urn:apac")
    private Err err;

    @XmlElement(name = "Desc", namespace = "urn:apac")
    private String errDesc;
}
