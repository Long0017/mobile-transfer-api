package com.jdb.mbapi.transtermbapi.model.v2.Banklist;

import com.jdb.mbapi.transtermbapi.domain.BankList;
import lombok.Data;

import java.util.List;

@Data
public class BankListV2Res {
    private List<BankList> bankList;
}
