package com.hr.salary.feign.fallback;

import com.hr.common.result.R;
import com.hr.salary.feign.SalaryClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 薪资服务 Feign 降级
 */
@Slf4j
@Component
public class SalaryClientFallback implements SalaryClient {

    @Override
    public R<Map<String, Object>> getLatestResult(Long personId) {
        log.warn("SalaryClient.getLatestResult 降级: personId={}", personId);
        return R.fail("薪资服务暂不可用");
    }

    @Override
    public R<Map<String, Object>> getResultByPeriod(Long personId, String period) {
        log.warn("SalaryClient.getResultByPeriod 降级: personId={}, period={}", personId, period);
        return R.fail("薪资服务暂不可用");
    }
}