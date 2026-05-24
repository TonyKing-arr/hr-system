package com.hr.common.config.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.Retryer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Feign 全局配置
 */
@Slf4j
@Configuration
@ConditionalOnClass(feign.Feign.class)
public class FeignConfig {

    /**
     * 请求拦截器：传递请求头（如 Token、TraceId）
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 传递 TraceId 用于链路追踪
                template.header("X-Trace-Id", java.util.UUID.randomUUID().toString());
            }
        };
    }

    /**
     * 重试器：默认不重试，由各模块按需覆盖
     */
    @Bean
    public Retryer feignRetryer() {
        return Retryer.NEVER_RETRY;
    }
}