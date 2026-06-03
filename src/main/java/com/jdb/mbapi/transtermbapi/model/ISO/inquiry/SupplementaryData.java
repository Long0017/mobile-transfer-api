package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class SupplementaryData {
    @XmlElement(name = "PlcAndNm", namespace = "urn:apac")
    private String plcAndNm;

    @XmlElement(name = "Envlp", namespace = "urn:apac")
    private Envelope envlp;
}




