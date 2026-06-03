package com.jdb.mbapi.transtermbapi.repository;

import com.jdb.mbapi.transtermbapi.model.v2.RecordTdTopUp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface CreateTopUpTDRepo extends JpaRepository<RecordTdTopUp, Long> {
}
