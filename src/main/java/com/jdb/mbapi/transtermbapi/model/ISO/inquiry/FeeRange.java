package com.jdb.mbapi.transtermbapi.model.ISO.inquiry;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class FeeRange {

    @XmlElement(name = "FrmAmt", namespace = "urn:apac")
    private BigDecimal frmAmt;

    @XmlElement(name = "FeeAmt", namespace = "urn:apac")
    private BigDecimal feeAmt=BigDecimal.ZERO;

    @XmlElement(name = "FeePct", namespace = "urn:apac")
    private BigDecimal feePercent=BigDecimal.ZERO;
}
