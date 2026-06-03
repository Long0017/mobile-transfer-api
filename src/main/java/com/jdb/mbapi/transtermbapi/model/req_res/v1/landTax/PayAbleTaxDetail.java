package com.jdb.mbapi.transtermbapi.model.req_res.v1.landTax;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PayAbleTaxDetail {


    private String landType="";

 
    private String landArea="";


    private String landSubArea="";

 
    private String landCategory="";

 
    private String landSubCategory="";


    private BigDecimal surFace=BigDecimal.ZERO;

 
    private BigDecimal taxAmount=BigDecimal.ZERO;

    
    private String description="";

 
    private BigDecimal taxRate=BigDecimal.ZERO;

  
    private BigDecimal fineAmount=BigDecimal.ZERO;

  
    private String fineNote="";
}
