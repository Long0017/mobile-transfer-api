package com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PaymentAbleTax {
    
    private List<PayAbleTaxDetail> taxDetails;
  
}
