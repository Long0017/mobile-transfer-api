package com.jdb.mbapi.transtermbapi.util.lapnet;

//import lombok.AllArgsConstructor;
import lombok.Data;

@Data
//@AllArgsConstructor
public class GetTransactionReq {
    private String frommember;
    private String reference;
}
