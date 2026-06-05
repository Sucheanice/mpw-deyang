package cn.ccyy.mappingwisdom.framework.redis.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.redisson.spring.starter.RedissonAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.nio.charset.StandardCharsets;

/**
 * Redis 配置类
 */
@AutoConfiguration(before = RedissonAutoConfiguration.class) // 目的：使用自己定义的 RedisTemplate Bean
public class MwRedisAutoConfiguration {

    /**
     * 创建 RedisTemplate Bean，使用 JSON 序列化方式
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        // 创建 RedisTemplate 对象
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        // 设置 RedisConnection 工厂。😈 它就是实现多种 Java Redis 客户端接入的秘密工厂。感兴趣的胖友，可以自己去撸下。
        template.setConnectionFactory(factory);
        // 使用 String 序列化方式，序列化 KEY 。
        template.setKeySerializer(RedisSerializer.string());
        template.setHashKeySerializer(RedisSerializer.string());
        // 使用 JSON 序列化方式（库是 Jackson ），序列化 VALUE 。
        template.setValueSerializer(buildRedisSerializer());
        template.setHashValueSerializer(buildRedisSerializer());
        return template;
    }

    public static RedisSerializer<?> buildRedisSerializer() {
        ObjectMapper objectMapper = new ObjectMapper();
        // 解决 LocalDateTime 的序列化
        objectMapper.registerModules(new JavaTimeModule());
        // 配置类型映射，处理旧包名到新包名的映射
        objectMapper.configure(DeserializationFeature.FAIL_ON_INVALID_SUBTYPE, false);
        // 使用 activateDefaultTyping 方法配置类型信息
        objectMapper.activateDefaultTyping(
            LaissezFaireSubTypeValidator.instance,
            ObjectMapper.DefaultTyping.NON_FINAL,
            com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY
        );
        // 返回自定义的序列化器，处理包名映射
        return new PackageNameMappingRedisSerializer(objectMapper);
    }

    /**
     * 自定义 Redis 序列化器，处理旧包名到新包名的映射
     */
    private static class PackageNameMappingRedisSerializer implements RedisSerializer<Object> {
        
        private final org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer delegate;

        public PackageNameMappingRedisSerializer(ObjectMapper objectMapper) {
            this.delegate = new org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer(objectMapper);
        }

        @Override
        public byte[] serialize(Object obj) throws org.springframework.data.redis.serializer.SerializationException {
            return delegate.serialize(obj);
        }

        @Override
        public Object deserialize(byte[] bytes) throws org.springframework.data.redis.serializer.SerializationException {
            if (bytes == null || bytes.length == 0) {
                return null;
            }
            
            try {
                // 将字节数组转换为字符串
                String json = new String(bytes, StandardCharsets.UTF_8);
                // 处理旧包名到新包名的映射
                String mappedJson = mapOldPackageToNew(json);
                // 使用 delegate 反序列化
                return delegate.deserialize(mappedJson.getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                // 如果映射失败，尝试直接反序列化
                return delegate.deserialize(bytes);
            }
        }

        /**
         * 将 JSON 字符串中的旧包名映射到新包名
         * cn.iocoder.yudao -> cn.ccyy.mappingwisdom
         */
        private String mapOldPackageToNew(String json) {
            if (json == null || !json.contains("cn.iocoder.yudao")) {
                return json;
            }
            // 使用正则表达式替换所有出现的旧包名（包括 @class 字段和其他可能的位置）
            return json.replaceAll("\"cn\\.iocoder\\.yudao", "\"cn.ccyy.mappingwisdom");
        }
    }

}
