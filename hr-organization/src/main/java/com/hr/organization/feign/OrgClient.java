package com.hr.organization.feign;

import com.hr.common.result.R;
import com.hr.organization.feign.fallback.OrgClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 组织架构服务 Feign 客户端
 */
@FeignClient(
        name = "hr-organization",
        path = "/org",
        fallback = OrgClientFallback.class
)
public interface OrgClient {

    @GetMapping("/unit/{id}")
    R<Map<String, Object>> getOrgUnit(@PathVariable("id") Long id);

    @GetMapping("/unit/tree/{id}")
    R<List<Map<String, Object>>> getOrgTree(@PathVariable("id") Long id);

    @GetMapping("/post/{id}")
    R<Map<String, Object>> getPost(@PathVariable("id") Long id);

    @GetMapping("/post/by-unit")
    R<List<Map<String, Object>>> listPostsByUnit(@RequestParam("unitId") Long unitId);
}