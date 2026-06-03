package com.jdb.mbapi.transtermbapi.util.security;

import lombok.Data;

@Data
public class SecVerifyReq {
    private String requestId;
    private String serviceName;
    private String functionName;
    private String token;
    private String singHash;
    private String data;
}
