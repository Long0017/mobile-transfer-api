package com.jdb.mbapi.transtermbapi.model.accInfo.V1;

import lombok.Data;

import java.util.List;

@Data
public class FeeListInfoV1 {
    private String currency;
    private List<FeeStructureV1> list;
}
