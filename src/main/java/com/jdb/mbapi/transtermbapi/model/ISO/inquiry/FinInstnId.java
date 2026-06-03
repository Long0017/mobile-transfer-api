package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class FinInstnId {

    @XmlElement(name = "ClrSysMmbId", namespace = "urn:apac")
    private ClrSysMmbId clrSysMmbId;

    @XmlElement(name = "BICFI", namespace = "urn:apac")
    private String bicfi;

    @XmlElement(name = "PstlAdr", namespace = "urn:apac")
    private PostalAddress pstlAdr;
}
