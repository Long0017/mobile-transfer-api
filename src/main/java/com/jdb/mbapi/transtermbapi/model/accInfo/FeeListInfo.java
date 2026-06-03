package com.jdb.mbapi.transtermbapi.model.accInfo;

import lombok.Data;

import java.util.List;

@Data
public class FeeListInfo {
    private String currency;
    private List<FeeStructure> list;
}
