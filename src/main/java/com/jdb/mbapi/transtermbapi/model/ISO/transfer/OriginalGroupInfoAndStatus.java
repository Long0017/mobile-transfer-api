package com.jdb.mbapi.transtermbapi.model.ISO.transfer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class OriginalGroupInfoAndStatus {
    @XmlElement(name = "OrgnlMsgId", namespace = "urn:apac")
    private String originalMsgId;

    @XmlElement(name = "OrgnlMsgNmId", namespace = "urn:apac")
    private String originalMsgNameId;

    @XmlElement(name = "OrgnlCreDtTm", namespace = "urn:apac")
    private String originalCreateDateTime;

    @XmlElement(name = "OrgnlNbOfTxs", namespace = "urn:apac")
    private int originalNumberOfTxs;

}
