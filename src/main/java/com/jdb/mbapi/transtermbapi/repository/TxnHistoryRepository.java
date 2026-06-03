package com.jdb.mbapi.transtermbapi.repository;

import com.jdb.mbapi.transtermbapi.domain.TxnHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository

public interface TxnHistoryRepository extends JpaRepository<TxnHistory, String> {

    @Query(value = "SELECT TRN_REF_NO, EXT_REF_NO, FUNCTION_CODE, SOURCE_CUST_NO, SOURCE_ACC, SOURCE_ACC_NAME, SOURCE_CCY, DEST_CUST_NO, DEST_ACC, DEST_ACC_NAME, DEST_CCY, COMPANY_ID, BILL_CODE, BILL_NO, BILL_NAME, BILL_DESC, PROVINCE_ID, SOURCE_TRN_AMOUNT, LCY_AMT, FEE_AMT,  FEE_LCY_AMT, MEMO, IMG_URL, MAKER_STAMP FROM  TBL_MB_TRANSFER WHERE TITLE='CREATE' AND TRN_REF_NO=?1", nativeQuery = true)
    TxnHistory findTxnHisByRefNo(String refNo);
}
