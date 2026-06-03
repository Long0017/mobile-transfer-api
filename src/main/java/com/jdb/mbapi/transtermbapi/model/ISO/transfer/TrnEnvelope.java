package com.jdb.mbapi.transtermbapi.model.ISO.transfer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class TrnEnvelope {

    @XmlElement(name = "AdditionalData", namespace = "urn:apac")
    private AdditionalData additionalData;

}
