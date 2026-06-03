package com.jdb.mbapi.transtermbapi.service;

import com.google.gson.Gson;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyReq;
import com.jdb.mbapi.transtermbapi.util.security.SecVerifyRes;
import com.jdb.mbapi.transtermbapi.util.security.SecurityUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


@Service
public class SecurityService {

    @Value("${spring.application.name}")
    String appName;

    @Value("${security.hash.enable}")
    private Boolean hash;

    @Autowired
    private LoggingService loggingService;

    @Autowired
    private SecurityUtil securityUtil;

    @Autowired
    HttpServletRequest httpReq;

    @Autowired
    Gson gson;
    public SecVerifyRes verifyData(String requestId, String functionName, Object body) {
        // set data

        SecVerifyRes secVerifyRes = new SecVerifyRes();
        try {
            SecVerifyReq secVerifyReq = new SecVerifyReq();
            secVerifyReq.setRequestId(requestId);
            secVerifyReq.setServiceName(appName);
            secVerifyReq.setFunctionName(functionName);
            secVerifyReq.setToken(httpReq.getHeader("Authorization"));
            secVerifyReq.setSingHash(httpReq.getHeader("SignedHash"));
            secVerifyReq.setData(gson.toJson(body));

            if (hash) {
                secVerifyRes = securityUtil.callSecurityVerify(secVerifyReq);
                loggingService.logInfo(secVerifyReq.getRequestId(), "SignHashVerify", "Service has off Verify data", "data: " + secVerifyReq, secVerifyRes);
            } else {
                secVerifyRes.setSuccess(true);
                secVerifyRes.setMessages("Config disable check token");

            }

        } catch (Exception e) {
            e.printStackTrace();
            loggingService.logError(requestId,"SignHashVerify", "SERVICE UNAVAILABLE, SignHash Verify fail", e.getMessage(), "");

            secVerifyRes.setSuccess(false);
            secVerifyRes.setMessages("SERVICE UNAVAILABLE");
        }

        return secVerifyRes;

    }
}
