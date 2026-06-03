package com.jdb.mbapi.transtermbapi.util.log;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "log-mbapi", url = "${microservice.logging.uri}")
public interface LoggingUtil {
    @PostMapping(value = "/logInfo/add", consumes = "application/json")
    public void callAddInfo(LogInfo logInfo);
}