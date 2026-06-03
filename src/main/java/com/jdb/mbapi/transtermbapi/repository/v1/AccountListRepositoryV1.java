package com.jdb.mbapi.transtermbapi.repository.v1;

import com.jdb.mbapi.transtermbapi.domain.v1.AccountListV1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface AccountListRepositoryV1 extends JpaRepository<AccountListV1, String > {

    @Query(value = "SELECT DISTINCT CUST_AC_NO, AC_DESC, ACCOUNT_TYPE, CCY, CUST_NO FROM VW_ACC_TXN_LIST WHERE CUST_AC_NO=?1", nativeQuery = true)
     AccountListV1 findAccByAccNo(String accountNo);

    @Query(value = "SELECT DISTINCT CUST_AC_NO, AC_DESC, ACCOUNT_TYPE, CCY, CUST_NO FROM VW_ACC_TXN_LIST WHERE CUST_NO=?1 AND SOURCE_CCY=?2 AND ACCOUNT_CLASS!='SAX2'", nativeQuery = true)
     List<AccountListV1> findAccByCustNo(String custNo, String sourceCcy);
    
    
    @Query(value = "SELECT DISTINCT CUST_AC_NO, AC_DESC, ACCOUNT_TYPE, CCY, CUST_NO FROM VW_ACC_TXN_LIST WHERE CUST_NO=?1 AND CCY=?2 AND ACCOUNT_CLASS!='SAX2'", nativeQuery = true)
     List<AccountListV1> findAccByCustNoSoureLAK(String custNo, String sourceCcy);

}
