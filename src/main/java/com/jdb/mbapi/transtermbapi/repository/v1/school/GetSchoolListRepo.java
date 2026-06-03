package com.jdb.mbapi.transtermbapi.repository.v1.school;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.jdb.mbapi.transtermbapi.model.req_res.v1.school.GetSchoolList;

@Repository
public interface GetSchoolListRepo extends JpaRepository<GetSchoolList, String> {
	@Query(value = "select  fn_get_school_list(?1,?2) as SCHOOLNAME from dual", nativeQuery = true)
	public GetSchoolList getSchoolList(String schoolCode, String language);
}
