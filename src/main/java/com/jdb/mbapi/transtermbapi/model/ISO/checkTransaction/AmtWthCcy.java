package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlValue;
import lombok.Data;

import java.math.BigDecimal;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class AmtWthCcy {
    @XmlValue
    private BigDecimal value;

    @XmlAttribute(name = "Ccy")
    private String currency;
}
