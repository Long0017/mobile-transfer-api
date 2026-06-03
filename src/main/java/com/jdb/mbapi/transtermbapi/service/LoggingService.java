package com.jdb.mbapi.transtermbapi.service;

import com.jdb.mbapi.transtermbapi.util.log.LogInfo;
import com.jdb.mbapi.transtermbapi.util.log.LoggingUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class LoggingService {

    @Value("${spring.application.name}")
    String appName;



    @Autowired
    private LoggingUtil loggingUtil;

    @Async
    public void logResSuccess(String requestId, String functionName, Object data) {
        LogInfo logInfo = new LogInfo();
        logInfo.setRequestId(requestId);
        logInfo.setServiceName(appName);
        logInfo.setFunctionName(functionName);
        logInfo.setTransTitle("CLIENT");
        logInfo.setTransStatus("SUCCESS");
        logInfo.setTransCode("200");
        logInfo.setTransMessage("RESPONSE HAS SUCCESS");
        logInfo.setTransDescription("");
        logInfo.setData(data);
         loggingUtil.callAddInfo(logInfo);
    }

    @Async
    public void logResError(String requestId, String functionName, String statusCode, String message, String mesagesDesc) {
        LogInfo logInfo = new LogInfo();
        logInfo.setRequestId(requestId);
        logInfo.setServiceName(appName);
        logInfo.setFunctionName(functionName);
        logInfo.setTransTitle("CLIENT");
        logInfo.setTransStatus("ERROR");
        logInfo.setTransCode(statusCode);
        logInfo.setTransMessage("RESPONSE "+ message);
        logInfo.setTransDescription(mesagesDesc);
        logInfo.setData("");
         loggingUtil.callAddInfo(logInfo);
    }

    @Async
    public void logInfo(String requestId, String functionName, String transMessage, String transDescription, Object data) {
        LogInfo logInfo = new LogInfo();
        logInfo.setRequestId(requestId);
        logInfo.setServiceName(appName);
        logInfo.setFunctionName(functionName);
        logInfo.setTransTitle("CLIENT");
        logInfo.setTransStatus("SUCCESS");
        logInfo.setTransCode("200");
        logInfo.setTransMessage(transMessage);
        logInfo.setTransDescription(transDescription);
        logInfo.setData(data);
        loggingUtil.callAddInfo(logInfo);
    }

    @Async
    public void logError(String requestId, String functionName, String transMessage, String transDescription, Object data) {
        LogInfo logInfo = new LogInfo();
        logInfo.setRequestId(requestId);
        logInfo.setServiceName(appName);
        logInfo.setFunctionName(functionName);
        logInfo.setTransTitle("SYSTEM");
        logInfo.setTransStatus("ERROR");
        logInfo.setTransCode("500");
        logInfo.setTransMessage(transMessage);
        logInfo.setTransDescription(transDescription);
        logInfo.setData(data);
        loggingUtil.callAddInfo(logInfo);
    }

    @Async
    public void logDebug(String requestId, String functionName, String transMessage, String transDescription, Object data) {
       // if (hasDebug){
            LogInfo logInfo = new LogInfo();
            logInfo.setRequestId(requestId);
            logInfo.setServiceName(appName);
            logInfo.setFunctionName(functionName);
            logInfo.setTransTitle("SYSTEM");
            logInfo.setTransStatus("DEBUG");
            logInfo.setTransCode("200");
            logInfo.setTransMessage(transMessage);
            logInfo.setTransDescription(transDescription);
            logInfo.setData(data);
            loggingUtil.callAddInfo(logInfo);
       // }

    }
}
