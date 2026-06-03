package com.jdb.mbapi.transtermbapi.model.ISO.checkTransaction;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class IntrBkSttlmAmt {

    @XmlElement(name = "AmtWthCcy", namespace = "urn:apac")

    private AmtWthCcy amtWthCcy;


}
