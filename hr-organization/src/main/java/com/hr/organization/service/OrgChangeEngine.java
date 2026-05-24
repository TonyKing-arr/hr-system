package com.hr.organization.service;

import com.hr.organization.dto.OrgChangeLogDTO;
import com.hr.organization.dto.OrgChangePreviewDTO;
import com.hr.organization.dto.OrgChangeRequestDTO;

import java.util.List;

/**
 * 组织变更生效引擎
 */
public interface OrgChangeEngine {

    /**
     * 预览变更影响
     */
    OrgChangePreviewDTO preview(OrgChangeRequestDTO request);

    /**
     * 执行变更
     */
    List<OrgChangeLogDTO> execute(OrgChangeRequestDTO request);

    /**
     * 获取变更历史
     */
    List<OrgChangeLogDTO> getHistory(Long orgId);
}