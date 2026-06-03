package com.jdb.mbapi.transtermbapi.util.log;

import lombok.Data;

@Data
public class LogInfo {
    private String requestId;
    private String serviceName;
    private String functionName;
    private String transTitle;          // CLIENT, SYSTEM,
    private String transStatus;         // SUCCESS, ERROR
    private String transCode;           // SUCCESS: 200 , ERROR: 400, 500
    private String transMessage;        // SUCCESS, SERVICE ERROR: SERVICE UNAVAILABLE
    private String transDescription;    // SUCCESS OR ERROR DESC
    private Object data;                // object body request response;
}