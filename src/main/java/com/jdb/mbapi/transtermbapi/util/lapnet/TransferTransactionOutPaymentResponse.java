package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;


@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransferTransactionOutPaymentResponse {
    
	
	private BigInteger id;
	
    private String result;

    private String reference;
    
    private Integer shouldrevert;

    private String time ;
   
    private Object originalmessage;
   
}
