package com.hr.salary.feign;

import com.hr.common.result.R;
import com.hr.salary.feign.fallback.SalaryClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 薪资服务 Feign 客户端
 */
@FeignClient(
        name = "hr-salary",
        path = "/salary",
        fallback = SalaryClientFallback.class
)
public interface SalaryClient {

    @GetMapping("/result/latest/{personId}")
    R<Map<String, Object>> getLatestResult(@PathVariable("personId") Long personId);

    @GetMapping("/result")
    R<Map<String, Object>> getResultByPeriod(
            @RequestParam("personId") Long personId,
            @RequestParam("period") String period);
}