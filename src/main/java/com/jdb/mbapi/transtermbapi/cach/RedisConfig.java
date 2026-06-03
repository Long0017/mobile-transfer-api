package com.jdb.mbapi.transtermbapi.cach;

import java.time.Duration;

import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.DefaultClientResources;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;

import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.annotation.JsonTypeInfo.As;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;

@Configuration
public class RedisConfig {

	@Value("${cache.redis.host}")
	private String redisHost;

	@Value("${cache.redis.port}")
	private Integer redisPort;
	
	@Value("${cache.redis.password}")
	private String password;

	@Value("${cache.redis.connectionExpire}")
	private Integer connectionExpire;



	@Bean(destroyMethod = "shutdown")
	public ClientResources clientResources() {
		return DefaultClientResources.create();
	}

	@Bean
	public LettuceConnectionFactory lettuceConnectionFactory(ClientResources clientResources) {
		try {
			RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration();
			redisStandaloneConfiguration.setHostName(redisHost);
			redisStandaloneConfiguration.setPort(redisPort);
			redisStandaloneConfiguration.setPassword(RedisPassword.of(password));

			GenericObjectPoolConfig<?> poolConfig = new GenericObjectPoolConfig<>();
			poolConfig.setMaxTotal(5); // Maximum number of connections in the pool
			poolConfig.setMaxIdle(3); // Maximum number of idle connections in the pool
			poolConfig.setMinIdle(1); // Minimum number of idle connections in the pool
			poolConfig.setMaxWaitMillis(30000); // Maximum wait time for a connection from the pool

			LettucePoolingClientConfiguration.LettucePoolingClientConfigurationBuilder poolingClientConfigurationBuilder = LettucePoolingClientConfiguration .builder();
			poolingClientConfigurationBuilder.commandTimeout(Duration.ofSeconds(connectionExpire));
			poolingClientConfigurationBuilder.clientResources(clientResources);
			poolingClientConfigurationBuilder.poolConfig(poolConfig);

			return new LettuceConnectionFactory(redisStandaloneConfiguration,  poolingClientConfigurationBuilder.build());
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Failed to create LettuceConnectionFactory", e);
		}
	}
//	@Bean
//	public JedisConnectionFactory jedisConnectionFactory() {
//		RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration();
//		configuration.setHostName(redisHost);
//		configuration.setPort(redisPort);
//		configuration.setPassword(password);
//		JedisClientConfiguration.JedisClientConfigurationBuilder builder = JedisClientConfiguration.builder();
//		builder.connectTimeout(Duration.ofMinutes(connectionExpire));
//		return new JedisConnectionFactory(configuration, builder.build());
//	}

	@Bean
	public RedisTemplate<String, Object> redisTemplate() {
		RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
		//redisTemplate.setConnectionFactory(jedisConnectionFactory());
		redisTemplate.setConnectionFactory(lettuceConnectionFactory(clientResources()));
		// key
		redisTemplate.setKeySerializer(this.jsonRedisSerializer());
		// value
		redisTemplate.setValueSerializer(this.jsonRedisSerializer());
		// value hashmap
		redisTemplate.setHashValueSerializer(this.jsonRedisSerializer());
		return redisTemplate;
	}

	protected GenericJackson2JsonRedisSerializer jsonRedisSerializer() {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.setVisibility(PropertyAccessor.ALL, Visibility.ANY);
			objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL, As.WRAPPER_ARRAY);
//			Jackson2JsonRedisSerializer<Object> jsonRedisSerializer = new Jackson2JsonRedisSerializer<Object>(Object.class);
//			jsonRedisSerializer.setObjectMapper(objectMapper);
            return new GenericJackson2JsonRedisSerializer(objectMapper);
		}catch (Exception e){
			e.printStackTrace();
			throw new RuntimeException("Failed to create Jackson2JsonRedisSerializer", e);
		}

	}

}
