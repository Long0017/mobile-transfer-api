package com.jdb.mbapi.transtermbapi.model.req_res.v1;

import com.jdb.mbapi.transtermbapi.domain.v1.AccountListResponseResultV1;
import com.jdb.mbapi.transtermbapi.model.accInfo.SourceAccountInfo;
import com.jdb.mbapi.transtermbapi.model.accInfo.V1.SourceAccountInfoV1;

import lombok.Data;

import java.util.List;

@Data
public class AccNoResV1 {
    private List<AccountListResponseResultV1> destAccountInfo;
    private List<SourceAccountInfoV1> sourceAccountInfo;
}
