package com.jdb.mbapi.transtermbapi.model.req_res;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class TxnHisReq {
    @NotBlank(message = "request Id is required")
    private String requestId;

    @NotBlank(message = "ref No is required")
    private String refNo;
    
   // @NotBlank(message = "language is required")
 	//private String language;
}
