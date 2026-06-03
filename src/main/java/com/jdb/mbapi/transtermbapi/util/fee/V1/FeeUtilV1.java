package com.jdb.mbapi.transtermbapi.util.fee.V1;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import com.jdb.mbapi.transtermbapi.util.fee.GetFeeReq;

@FeignClient(name = "fee-mbapi", url = "${microservice.fee.uri}")
public interface FeeUtilV1 {
    @PostMapping(value = "/fee/getFee", consumes = "application/json")
    public GetFeeResV1 callGetFee(GetFeeReq getFeeReq);

    @PostMapping(value = "/v1/fee/getFee", consumes = "application/json")
    public GetFeeResNewV1 callGetFeeV1(GetFeeReqNewV1 getFeeReq);

//    @PostMapping(value = "/fee/checkFee", consumes = "application/json")
//    public CheckFeeRes callCheckFee(CheckFeeReq checkFeeReq);
}
