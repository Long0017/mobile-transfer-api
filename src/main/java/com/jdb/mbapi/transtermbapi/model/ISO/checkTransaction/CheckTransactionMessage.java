package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;


import com.jdb.mbapi.transtermbapi.model.ISO.inquiry.AppHdr;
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
public class CheckTransactionMessage {
    @XmlElement(name = "AppHdr", namespace = "urn:apac")
    private AppHdr appHdr;


    @XmlElement(name = "RtrTran", namespace = "urn:apac")
    private RtrTran rtrTran;
}
