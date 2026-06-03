package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(
        name = "Message",
        namespace = "urn:apac"
)
@Data
public class Message {
    @XmlElement(name = "AppHdr", namespace = "urn:apac")
    private AppHdr appHdr;

    @XmlElement(name = "PrxyLookUpRsp", namespace = "urn:apac")
    private PrxyLookUpRsp prxyLookUpRsp;
}
