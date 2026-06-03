package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransferOutPaymentResponse {

    private String result;

    private String result_detail;

    private String reference;
    
    private Integer shouldrevert;

    private String time ;

    private Object originalmessage;



    private List details;
}
