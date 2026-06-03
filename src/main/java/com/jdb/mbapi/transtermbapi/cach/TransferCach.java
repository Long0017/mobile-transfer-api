package com.jdb.mbapi.transtermbapi.cach;

public interface TransferCach {

	 void SaveTransferRequest(CheckTransferRequest req);
	
	 CheckTransferRequest FindInfoByRequestId(String requestId);
}
