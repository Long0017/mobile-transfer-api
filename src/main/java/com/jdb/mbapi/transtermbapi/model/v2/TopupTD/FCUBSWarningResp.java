package com.jdb.mbapi.transtermbapi.model.v2.TopupTD;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class FCUBSWarningResp {
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "WARNING")
    private List<Warning> warnings;

}
