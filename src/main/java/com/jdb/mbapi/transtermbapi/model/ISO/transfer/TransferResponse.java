package com.jdb.mbapi.transtermbapi.model.ISO.transfer;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "Message", namespace = "urn:apac")
@Data
public class TransferResponse {
    @XmlElement(name = "AppHdr", namespace = "urn:apac")
    private TrnAppHdr appHdr;

    @XmlElement(name = "PaymentStatusReport", namespace = "urn:apac")
    private PaymentStatusReport paymentStatusReport;
}
