package com.jdb.mbapi.transtermbapi.model.req_res.v1.school;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "fn_get_school_list")
public class GetSchoolList {
	@Id

	@Column(name = "SCHOOLNAME")
	private String schoolName;
}
