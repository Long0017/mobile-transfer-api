package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class Rgstr {

    @XmlElement(name = "DsplNm", namespace = "urn:apac")
    private String dsplNm;

    @XmlElement(name = "Agt", namespace = "urn:apac")
    private Agent agt;

    @XmlElement(name = "Acct", namespace = "urn:apac")
    private Account acct;
}
