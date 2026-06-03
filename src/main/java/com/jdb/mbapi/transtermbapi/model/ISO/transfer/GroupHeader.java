package com.jdb.mbapi.transtermbapi.model.ISO.transfer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class GroupHeader {
    @XmlElement(name = "MsgId", namespace = "urn:apac")
    private String msgId;

    @XmlElement(name = "CreDtTm", namespace = "urn:apac")
    private String creDtTm;

}
