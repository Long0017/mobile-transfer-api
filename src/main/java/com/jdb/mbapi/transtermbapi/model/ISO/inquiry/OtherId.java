package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class OtherId {

    @XmlElement(name = "Id", namespace = "urn:apac")
    private String id;
}
