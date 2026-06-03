package com.jdb.mbapi.transtermbapi.model.v2.TopupTD;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorItem {
    @JacksonXmlProperty(localName = "ECODE")
    private String code;
    @JacksonXmlProperty(localName = "EDESC")
    private String desc;
}
