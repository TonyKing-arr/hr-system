package com.hr.person.feign;

import com.hr.common.result.R;
import com.hr.person.feign.fallback.PersonClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 人员服务 Feign 客户端
 */
@FeignClient(
        name = "hr-person",
        path = "/person",
        fallback = PersonClientFallback.class
)
public interface PersonClient {

    @GetMapping("/{id}")
    R<Map<String, Object>> getById(@PathVariable("id") Long id);

    @GetMapping("/{id}/exists")
    R<Boolean> existsById(@PathVariable("id") Long id);

    @GetMapping("/ids")
    R<List<Map<String, Object>>> listByIds(@RequestParam("ids") List<Long> ids);
}