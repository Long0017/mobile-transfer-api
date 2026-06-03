package com.jdb.mbapi.transtermbapi.model.v2.purpose;

import lombok.Data;

import java.util.List;

@Data
public class PurposeData {
    private int status;
    private String message;
    private List<PurposeInfo> purposeInfo;
}
