package com.jdb.mbapi.transtermbapi.model.v2.TopupTD;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreateTDTopupResponse {
    @JacksonXmlProperty(localName = "FCUBS_HEADER")
    private FCUBSHeader header;
    @JacksonXmlProperty(localName = "FCUBS_BODY")
    private FCUBSBodyResponse body;
}
