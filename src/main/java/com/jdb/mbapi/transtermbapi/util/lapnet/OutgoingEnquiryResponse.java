package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OutgoingEnquiryResponse {
    private String result;
    private String reference;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Bangkok")
    private String time = (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")).format(new Date());
    private Object originalmessage;
    private String accountname;
    private String accountlocation;
    private String accountphone;
    private String invoice;
    private String terminal;
    private BigDecimal amount;
    private String purposerequired;
    private String purpose;
    private String accountccy;
    private Object feelist;
    @JsonIgnoreProperties
    private String title;
    @JsonIgnoreProperties
    private String status;
    @JsonIgnoreProperties
    private String type;
    @JsonIgnoreProperties
    private List details;
}
