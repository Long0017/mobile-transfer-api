package com.jdb.mbapi.transtermbapi.model.v2.feeAndRate;

import lombok.Data;

@Data
public class PercentageFees {
    private String currency;
    private String atLeast;
    private String percent;
}
