package com.jdb.mbapi.transtermbapi.repository.insurance;

import com.jdb.mbapi.transtermbapi.model.lvi.InsurancePaymentInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;

@Repository

public interface InsurancePaymentInfoRepo extends JpaRepository<InsurancePaymentInfo, BigInteger> {
    @Query(value = "SELECT * FROM TBL_INSURANCE_PAYMENT_INFO WHERE TRNREF_NO = ?1", nativeQuery = true)
    InsurancePaymentInfo findInsurance(String trnRefNo);

}
