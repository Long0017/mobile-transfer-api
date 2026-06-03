package com.jdb.mbapi.transtermbapi.model.req_res;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class BankListReq {
    @NotBlank(message = "request Id is required")
    private String requestId;
    
   // @NotBlank(message = "language  is required")
   // private String language;
}
