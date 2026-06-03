package com.jdb.mbapi.transtermbapi.repository;

import com.jdb.mbapi.transtermbapi.domain.BankList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface BankListRepository extends JpaRepository<BankList, String> {

    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' ORDER BY SORT_ON", nativeQuery = true)
    List<BankList> findAllOpen();
    
    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME_LA as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' ORDER BY SORT_ON", nativeQuery = true)
    List<BankList> findAllOpenLA();
    
    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME_TH as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' ORDER BY SORT_ON", nativeQuery = true)
    List<BankList> findAllOpenTH();
    
    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME_CN as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' ORDER BY SORT_ON", nativeQuery = true)
    List<BankList> findAllOpenCN();

    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME_RU as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' ORDER BY SORT_ON", nativeQuery = true)
    List<BankList> findAllOpenRU();

    
    
    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' and bank_short_name=?1 ORDER BY SORT_ON", nativeQuery = true)
    BankList findBankOpen(String bankCode);
    
    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME_LA as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' and bank_short_name=?1 ORDER BY SORT_ON", nativeQuery = true)
    BankList findBankOpenLA(String bankCode);
    
    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME_TH as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' and bank_short_name=?1 ORDER BY SORT_ON", nativeQuery = true)
    BankList findBankOpenTH(String bankCode);
    
    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME_CN as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' and bank_short_name=?1 ORDER BY SORT_ON", nativeQuery = true)
    BankList findBankOpenCN(String bankCode);
    
    @Query(value = "SELECT BANK_SHORT_NAME, BANK_FULL_NAME_RU as BANK_NAME FROM TBL_MB_BANKLIST WHERE BANK_STATUS='O' and bank_short_name=?1 ORDER BY SORT_ON", nativeQuery = true)
    BankList findBankOpenRU(String bankCode);

}
