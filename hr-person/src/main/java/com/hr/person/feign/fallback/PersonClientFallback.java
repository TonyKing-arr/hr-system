package com.hr.person.feign.fallback;

import com.hr.common.result.R;
import com.hr.person.feign.PersonClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 人员服务 Feign 降级
 */
@Slf4j
@Component
public class PersonClientFallback implements PersonClient {

    @Override
    public R<Map<String, Object>> getById(Long id) {
        log.warn("PersonClient.getById 降级: id={}", id);
        return R.fail("人员服务暂不可用");
    }

    @Override
    public R<Boolean> existsById(Long id) {
        log.warn("PersonClient.existsById 降级: id={}", id);
        return R.ok(false);
    }

    @Override
    public R<List<Map<String, Object>>> listByIds(List<Long> ids) {
        log.warn("PersonClient.listByIds 降级: ids={}", ids);
        return R.ok(Collections.emptyList());
    }
}