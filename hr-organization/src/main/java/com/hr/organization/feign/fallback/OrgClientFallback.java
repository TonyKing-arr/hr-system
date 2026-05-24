package com.hr.organization.feign.fallback;

import com.hr.common.result.R;
import com.hr.organization.feign.OrgClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 组织服务 Feign 降级
 */
@Slf4j
@Component
public class OrgClientFallback implements OrgClient {

    @Override
    public R<Map<String, Object>> getOrgUnit(Long id) {
        log.warn("OrgClient.getOrgUnit 降级: id={}", id);
        return R.fail("组织服务暂不可用");
    }

    @Override
    public R<List<Map<String, Object>>> getOrgTree(Long id) {
        log.warn("OrgClient.getOrgTree 降级: id={}", id);
        return R.ok(Collections.emptyList());
    }

    @Override
    public R<Map<String, Object>> getPost(Long id) {
        log.warn("OrgClient.getPost 降级: id={}", id);
        return R.fail("组织服务暂不可用");
    }

    @Override
    public R<List<Map<String, Object>>> listPostsByUnit(Long unitId) {
        log.warn("OrgClient.listPostsByUnit 降级: unitId={}", unitId);
        return R.ok(Collections.emptyList());
    }
}