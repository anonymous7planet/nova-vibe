package com.nova.anonymousplanet.client.config;

import com.nova.anonymousplanet.client.feign.FeignErrorDecoder;
import com.nova.anonymousplanet.client.feign.TraceIdRequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 모든 FeignClient에 traceId 전파와 공통 에러 디코딩을 적용한다.
 */
@AutoConfiguration
public class NovaClientAutoConfiguration {

    @Bean
    public TraceIdRequestInterceptor traceIdRequestInterceptor() {
        return new TraceIdRequestInterceptor();
    }

    @Bean
    @ConditionalOnMissingBean(ErrorDecoder.class)
    public ErrorDecoder feignErrorDecoder() {
        return new FeignErrorDecoder();
    }
}
