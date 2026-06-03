package com.jdb.mbapi.transtermbapi.model.v2.TopupTD;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FCUBSHeader {
    @JacksonXmlProperty(localName = "SOURCE")
    private String source;
    @JacksonXmlProperty(localName = "UBSCOMP")
    private String ubsComp;
    @JacksonXmlProperty(localName = "MSGID")
    private String msgId;
    @JacksonXmlProperty(localName = "CORRELID")
    private String correlId;
    @JacksonXmlProperty(localName = "USERID")
    private String userId;
    @JacksonXmlProperty(localName = "ENTITY")
    private String entity;
    @JacksonXmlProperty(localName = "BRANCH")
    private String branch;
    @JacksonXmlProperty(localName = "MODULEID")
    private String moduleId;
    @JacksonXmlProperty(localName = "SERVICE")
    private String service;
    @JacksonXmlProperty(localName = "OPERATION")
    private String operation;
    @JacksonXmlProperty(localName = "DESTINATION")
    private String destination;
    @JacksonXmlProperty(localName = "FUNCTIONID")
    private String functionId;
    @JacksonXmlProperty(localName = "ACTION")
    private String action;
    @JacksonXmlProperty(localName = "MSGSTAT")
    private String msgStat;
    @JacksonXmlProperty(localName = "ADDL")
    private ADDL addl;
}
