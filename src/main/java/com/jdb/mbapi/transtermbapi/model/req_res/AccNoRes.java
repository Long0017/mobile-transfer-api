package com.jdb.mbapi.transtermbapi.model.req_res;

import com.jdb.mbapi.transtermbapi.domain.AccountList;
import com.jdb.mbapi.transtermbapi.model.accInfo.SourceAccountInfo;
import lombok.Data;

import java.util.List;

@Data
public class AccNoRes {
    private List<AccountList> destAccountInfo;
    private List<SourceAccountInfo> sourceAccountInfo;
}
