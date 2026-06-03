package com.jdb.mbapi.transtermbapi.model.lapnet;

import lombok.Data;

import java.math.BigDecimal;

@Data

public class Thb {
	
	private BigDecimal from;


	private BigDecimal feeamount=BigDecimal.ZERO;

	private BigDecimal feepercent=BigDecimal.ZERO;
}
