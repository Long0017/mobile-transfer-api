package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data

public class PrxyLookUpRsp {
    @XmlElement(name = "GrpHdr", namespace = "urn:apac")
    private GrpHdr grpHdr;

    @XmlElement(name = "OrgnlTxRef", namespace = "urn:apac")
    private OrgnlTxRef orgnlTxRef;

    @XmlElement(name = "OrgnlGrpInf", namespace = "urn:apac")
    private OrgnlGrpInf orgnlGrpInf;

    @XmlElement(name = "RgstRsp", namespace = "urn:apac")
    private RgstRsp rgstRsp;

    @XmlElement(name = "SplmtryData", namespace = "urn:apac")
    private SupplementaryData splmtryData;
}




