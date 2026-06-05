package cn.ccyy.mappingwisdom.framework.idempotent.config;

import cn.ccyy.mappingwisdom.framework.idempotent.core.aop.IdempotentAspect;
import cn.ccyy.mappingwisdom.framework.idempotent.core.keyresolver.impl.DefaultIdempotentKeyResolver;
import cn.ccyy.mappingwisdom.framework.idempotent.core.keyresolver.impl.ExpressionIdempotentKeyResolver;
import cn.ccyy.mappingwisdom.framework.idempotent.core.keyresolver.IdempotentKeyResolver;
import cn.ccyy.mappingwisdom.framework.idempotent.core.keyresolver.impl.UserIdempotentKeyResolver;
import cn.ccyy.mappingwisdom.framework.idempotent.core.redis.IdempotentRedisDAO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import cn.ccyy.mappingwisdom.framework.redis.config.MwRedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

@AutoConfiguration(after = MwRedisAutoConfiguration.class)
public class MwIdempotentConfiguration {

    @Bean
    public IdempotentAspect idempotentAspect(List<IdempotentKeyResolver> keyResolvers, IdempotentRedisDAO idempotentRedisDAO) {
        return new IdempotentAspect(keyResolvers, idempotentRedisDAO);
    }

    @Bean
    public IdempotentRedisDAO idempotentRedisDAO(StringRedisTemplate stringRedisTemplate) {
        return new IdempotentRedisDAO(stringRedisTemplate);
    }

    // ========== 各种 IdempotentKeyResolver Bean ==========

    @Bean
    public DefaultIdempotentKeyResolver defaultIdempotentKeyResolver() {
        return new DefaultIdempotentKeyResolver();
    }

    @Bean
    public UserIdempotentKeyResolver userIdempotentKeyResolver() {
        return new UserIdempotentKeyResolver();
    }

    @Bean
    public ExpressionIdempotentKeyResolver expressionIdempotentKeyResolver() {
        return new ExpressionIdempotentKeyResolver();
    }

}
