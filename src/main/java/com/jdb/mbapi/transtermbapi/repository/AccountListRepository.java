package com.jdb.mbapi.transtermbapi.repository;

import com.jdb.mbapi.transtermbapi.domain.AccountList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface AccountListRepository extends JpaRepository<AccountList, String > {

    @Query(value = "SELECT CUST_AC_NO, AC_DESC, ACCOUNT_TYPE, CCY, CUST_NO FROM VW_ACC_TXN_LIST WHERE CUST_AC_NO=?1", nativeQuery = true)
    AccountList findAccByAccNo(String accountNo);

    @Query(value = "SELECT DISTINCT CUST_AC_NO, AC_DESC, ACCOUNT_TYPE, CCY, CUST_NO FROM VW_ACC_TXN_LIST WHERE CUST_NO=?1 AND SOURCE_CCY=?2 AND ACCOUNT_CLASS!='SAX2'", nativeQuery = true)
    List<AccountList> findAccByCustNo(String custNo, String sourceCcy);

}
