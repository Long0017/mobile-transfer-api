package com.jdb.mbapi.transtermbapi.model.ISO.transfer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class RtrRsnInf {
    @XmlElement(name = "Rsn", namespace = "urn:apac")
    private Rsn rsn;

    @XmlElement(name = "AddtlInf", namespace = "urn:apac")
    private String addtlInf ;
}
