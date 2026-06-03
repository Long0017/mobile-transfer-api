package com.jdb.mbapi.transtermbapi.util.fee;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "fee-mbapi", url = "${microservice.fee.uri}")
public interface FeeUtil {
    @PostMapping(value = "/fee/getFee", consumes = "application/json")
    public GetFeeRes callGetFee(GetFeeReq getFeeReq);

//    @PostMapping(value = "/fee/checkFee", consumes = "application/json")
//    public CheckFeeRes callCheckFee(CheckFeeReq checkFeeReq);
}
