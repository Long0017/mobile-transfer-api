package com.jdb.mbapi.transtermbapi.model.lvi;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Insurance {




    private String vehicleCode;


    private String vehicleName;


    private String packageCode;


    private String packageName;


    private String phoneNumber;


    private BigDecimal premium;


    private BigDecimal paid;


    private BigDecimal discount;


    private String referralCode;


    private String certificateNo;


    private String insuredName;


    private String insuredIdType;


    private String insuredIdNo;

    private String insuredBirthday;
}
