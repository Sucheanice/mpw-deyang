package cn.ccyy.mappingwisdom.framework.signature.config;

import cn.ccyy.mappingwisdom.framework.redis.config.MwRedisAutoConfiguration;
import cn.ccyy.mappingwisdom.framework.signature.core.aop.ApiSignatureAspect;
import cn.ccyy.mappingwisdom.framework.signature.core.redis.ApiSignatureRedisDAO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * HTTP API 签名的自动配置类
 *
 * @author Zhougang
 */
@AutoConfiguration(after = MwRedisAutoConfiguration.class)
public class MwApiSignatureAutoConfiguration {

    @Bean
    public ApiSignatureAspect signatureAspect(ApiSignatureRedisDAO signatureRedisDAO) {
        return new ApiSignatureAspect(signatureRedisDAO);
    }

    @Bean
    public ApiSignatureRedisDAO signatureRedisDAO(StringRedisTemplate stringRedisTemplate) {
        return new ApiSignatureRedisDAO(stringRedisTemplate);
    }

}
