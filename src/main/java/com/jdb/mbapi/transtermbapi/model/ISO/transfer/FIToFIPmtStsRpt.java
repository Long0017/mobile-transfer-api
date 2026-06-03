package com.jdb.mbapi.transtermbapi.model.ISO.transfer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class FIToFIPmtStsRpt {

    @XmlElement(name = "GrpHdr", namespace = "urn:apac")
    private GroupHeader grpHdr;

    @XmlElement(name = "OrgnlGrpInfAndSts", namespace = "urn:apac")
    private OriginalGroupInfoAndStatus originalGroupInfo;

    @XmlElement(name = "TxInfAndSts", namespace = "urn:apac")
    private TransactionInfoAndStatus txInfo;

    @XmlElement(name = "SplmtryData", namespace = "urn:apac")
    private TrnSupplementaryData supplementaryData;

}
