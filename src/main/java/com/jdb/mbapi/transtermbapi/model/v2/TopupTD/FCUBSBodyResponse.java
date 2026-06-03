package com.jdb.mbapi.transtermbapi.model.v2.TopupTD;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FCUBSBodyResponse {
    @JacksonXmlProperty(localName = "Tdtopup-Detail-Full")
    private TdTopupDetailFull detailFull;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "FCUBS_WARNING_RESP")
    private FCUBSWarningResp warningResp;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "FCUBS_ERROR_RESP")
    private FCUBSErrorResp errorResp;

}
