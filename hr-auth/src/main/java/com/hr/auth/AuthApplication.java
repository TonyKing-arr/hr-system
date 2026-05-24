package com.hr.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * HR 认证授权服务
 */
@SpringBootApplication(scanBasePackages = {"com.hr.auth", "com.hr.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.hr")
@MapperScan("com.hr.auth.mapper")
public class AuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}