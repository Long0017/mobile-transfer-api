package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class RgstRsp {
    @XmlElement(name = "PrxRspSts", namespace = "urn:apac")
    private String prxRspSts;

    @XmlElement(name = "Rgstr", namespace = "urn:apac")
    private Rgstr rgstr;
}





