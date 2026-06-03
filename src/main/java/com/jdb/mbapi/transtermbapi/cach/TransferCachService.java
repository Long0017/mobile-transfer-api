package com.jdb.mbapi.transtermbapi.cach;

import java.util.concurrent.TimeUnit;


import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;


@Service
public class TransferCachService  implements TransferCach{
	@Value("${cache.redis.expired}")
	Integer cachExpired;
	private static final String T_KEY = "TRANSFER_REQUEST";

	private final RedisTemplate<String, Object> redisTemplate;
	private HashOperations<String, String, CheckTransferRequest> hashOperations;
	
	public  TransferCachService(RedisTemplate<String, Object> redisTemplate) {
		this.redisTemplate = redisTemplate;
		
	}
	
	@PostConstruct
	public void init() {
		hashOperations=redisTemplate.opsForHash();
	}

	@Override
	public void SaveTransferRequest(CheckTransferRequest req) {
		// TODO Auto-generated method stub
		hashOperations.put(T_KEY, req.getRequestId().trim(), req);
		this.redisTemplate.expire(T_KEY, cachExpired,TimeUnit.MINUTES);
		
	}

	@Override
	public CheckTransferRequest FindInfoByRequestId(String requestId) {
		// TODO Auto-generated method stub
		return hashOperations.get(T_KEY, requestId);
	}
	
	

}
