package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InquiryResponse {
    private Integer id;
    private String result;
    private String time;
    private String accountname;
    private String accountccy;
}
