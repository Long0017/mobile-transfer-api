package com.jdb.mbapi.transtermbapi.model.lapnet;


import lombok.Data;

@Data
public class LapnetCreateTxn {
    private Boolean status;
    private Boolean shouldrevert;
    private String message;

}
