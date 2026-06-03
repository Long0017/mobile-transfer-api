package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class Envelope {

    @XmlElement(name = "FeeCcy", namespace = "urn:apac")
    private String feeCcy;

    @XmlElement(name = "FeeList", namespace = "urn:apac")
    private FeeList feeList;
}
