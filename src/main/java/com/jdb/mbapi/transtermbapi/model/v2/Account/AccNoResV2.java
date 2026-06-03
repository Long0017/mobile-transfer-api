package com.jdb.mbapi.transtermbapi.model.v2.Account;

import lombok.Data;

import java.util.List;

@Data
public class AccNoResV2 {
    private List<DestinationAccRes> destinations;
}
