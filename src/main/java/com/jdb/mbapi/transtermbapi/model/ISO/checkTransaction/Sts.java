package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class Sts {
    @XmlElement(name = "Cd", namespace = "urn:apac")
    private Cd cd;

    @XmlElement(name = "DtTm", namespace = "urn:apac")
    private DtTm dtTm;

    @XmlElement(name = "Rsn", namespace = "urn:apac")
    private checkRsn rsn;
}
