package com.ruoyi.module.utils;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;

public class redisTg {
   public static RedisClient client;
   public static StatefulRedisConnection<String, String> connection;
   static {
	   RedisURI redisUri = RedisURI.builder()
               .withHost("128.199.200.36").withPort(6389).withPassword("aqi6tAqQeICounDN")
               .withTimeout(Duration.of(10, ChronoUnit.SECONDS))
               .build();
       client = RedisClient.create(redisUri);
       // connection, 线程安全的长连接，连接丢失时会自动重连，直到调用 close 关闭连接。
        connection = client.connect();
        
//       RedisStringCommands<String, String> sync = connection.sync();
//       // sync, 默认超时时间为 60s. 
//       sync.set("host", "note.abeffect.com");
//       String value = sync.get("host");
//       System.out.println(value);
//
//       // close connection
//       connection.close();
//       // shutdown
//       client.shutdown();
   }
}
