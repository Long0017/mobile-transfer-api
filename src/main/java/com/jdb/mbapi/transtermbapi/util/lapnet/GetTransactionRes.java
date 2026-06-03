package com.jdb.mbapi.transtermbapi.util.lapnet;

import lombok.Data;

@Data

public class GetTransactionRes {
    private InquiryRequest inquiryrequest;
    private InquiryResponseTransaction inquiryresponse;
    private TransferTransactionOutPaymentRequest transferrequest;
    private TransferTransactionOutPaymentResponse transferresponse;
}
