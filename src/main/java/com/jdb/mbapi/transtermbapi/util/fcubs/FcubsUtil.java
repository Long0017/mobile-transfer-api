package com.jdb.mbapi.transtermbapi.util.fcubs;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "fcubs-mbapi", url = "${microservice.fcubs.uri}")
public interface FcubsUtil {
    @PostMapping(value = "/fcubs/createTransaction", consumes = "application/json")
    public TransferRes callCreate(TransferReq transferReq);

    @PostMapping(value = "/fcubs/reverseTransaction", consumes = "application/json")
    public RevertRes callReverse(RevertReq revertReq);

}

