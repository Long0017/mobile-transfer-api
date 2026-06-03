package com.jdb.mbapi.transtermbapi.model.req_res.v1;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class TxnHisReqV1 {
    @NotBlank(message = "request Id is required")
    private String requestId;

    @NotBlank(message = "ref No is required")
    private String refNo;
    
    @NotBlank(message = "language is required")
	private String language;
}
