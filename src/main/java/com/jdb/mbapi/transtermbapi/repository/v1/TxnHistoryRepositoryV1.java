package com.jdb.mbapi.transtermbapi.repository.v1;

import com.jdb.mbapi.transtermbapi.domain.v1.TxnHistoryV1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository

public interface TxnHistoryRepositoryV1 extends JpaRepository<TxnHistoryV1, String> {

    @Query(value = "SELECT * FROM  TBL_MB_TRANSFER WHERE TITLE='CREATE' AND TRN_REF_NO=?1", nativeQuery = true)
    TxnHistoryV1 findTxnHisByRefNo(String refNo);
}
