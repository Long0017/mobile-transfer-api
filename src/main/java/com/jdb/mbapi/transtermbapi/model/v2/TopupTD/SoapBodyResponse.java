package com.jdb.mbapi.transtermbapi.model.v2.TopupTD;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SoapBodyResponse {
    @JacksonXmlProperty(localName = "CREATETDTOPUP_FSFS_RES", namespace = "http://fcubs.ofss.com/service/FCUBSAccService")
    private CreateTDTopupResponse createTDTopupResponse;
}
