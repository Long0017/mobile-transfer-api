package com.jdb.mbapi.transtermbapi.model.req_res.v1;

import lombok.Data;

@Data
public class GetDestNameResV1 {
	private String message;
	private Integer status;
	private String destName;
}
