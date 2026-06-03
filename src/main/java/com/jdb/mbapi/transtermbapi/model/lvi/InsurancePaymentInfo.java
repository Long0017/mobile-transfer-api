package com.jdb.mbapi.transtermbapi.model.lvi;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.math.BigInteger;

@Entity
@Data
@Table(name = "TBL_INSURANCE_PAYMENT_INFO")
public class InsurancePaymentInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "sequence")
    @SequenceGenerator(name = "sequence", sequenceName = "TBL_INSURANCE_PAYMENT_INFO_SEQ", allocationSize = 1)
    @Column(name = "IDS")
    private BigInteger id;


    @Column(name = "TRNREF_NO")
    private String trnRefNo;

    @Column(name = "VEHICLE_CODE")
    private String vehicleCode;

    @Column(name = "VEHICLE_NAME")
    private String vehicleName;

    @Column(name = "PACKAGE_CODE")
    private String packageCode;

    @Column(name = "PACKAGE_NAME")
    private String packageName;

    @Column(name = "PHONE_NUMBER")
    private String phoneNumber;

    @Column(name = "PREMIUM")
    private BigDecimal premium;

    @Column(name = "PAID")
    private BigDecimal paid;

    @Column(name = "DISCOUNT")
    private BigDecimal discount;

    @Column(name = "REFERRAL_CODE")
    private String referralCode;

    @Column(name = "CERTIFICATE_NO")
    private String certificateNo;

    @Column(name = "INSURED_NAME")
    private String insuredName;

    @Column(name = "INSURED_ID_TYPE")
    private String insuredIdType;

    @Column(name = "INSUREDID_NO")
    private String insuredIdNo;

    @Column(name = "DOB")
    private String dob;







}
