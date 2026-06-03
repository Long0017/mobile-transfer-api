package com.jdb.mbapi.transtermbapi.util.security;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "security-mbapi", url = "${microservice.security.uri}")
public interface SecurityUtil {
    @PostMapping(value = "/security/verifyToken", consumes = "application/json")
    public SecVerifyRes callSecurityVerify(SecVerifyReq secVerifyReq);
}
