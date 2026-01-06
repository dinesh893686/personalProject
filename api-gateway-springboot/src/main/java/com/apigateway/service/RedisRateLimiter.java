package com.apigateway.service;

import java.time.Duration;

@Service
public class RedisRateLimiter {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${rate.limit.max-requests:100}")
    private int maxRequests;

    @Value("${rate.limit.window-seconds:60}")
    private int windowSeconds;



    public boolean isAllowed(String key)
    {
        long currentTime = System.currentTimeMillis();
        long windowStart= currentTime-(windowSeconds*1000);
        ZSetOperations<String, Object> zSetOps= redisTemplate.opsForZSet();
        zSetOps.removeRangeByScore(key,0,windowStart);

        Long count = zSetOps.zCard(key);
        if(count==null)
        {
            count=0L;
        }
        if(count<maxRequests)
        {
            String uniqueId= UUID.randomUUID().toString();
            zSetOps.add(key,uniqueId,currentTime);
            redisTemplate.expire(key, Duration.ofSeconds(windowSeconds+10));
            return true;
        }
        return false;
    }
}
