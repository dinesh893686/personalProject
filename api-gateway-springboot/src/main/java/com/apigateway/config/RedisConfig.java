package com.apigateway.config;

import java.beans.BeanProperty;

@Configuration
public class RedisConfig {
    @Bean
    public  RedisConnectionFactory redisConnectionFactory()
    {
        return new LettuceConnectionFactory();
    }

    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory connectionFactory)
    {
        RedisTemplate<String, String> redisTemplate =new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
         // ⭐ ADD THESE - Makes data readable in Redis!
         StringRedisSerializer serializer = new StringRedisSerializer();
         template.setKeySerializer(serializer);
         template.setValueSerializer(serializer);
         template.setHashKeySerializer(serializer);
         template.setHashValueSerializer(serializer);
         
         // ⭐ ADD THIS - Initialize the template
         template.afterPropertiesSet(); 
        return redisTemplate;
    }
}
