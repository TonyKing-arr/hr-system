package com.hr.organization.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.common.dto.PageDTO;
import com.hr.organization.dto.*;
import com.hr.organization.entity.OrgPost;
import com.hr.organization.entity.OrgUnit;

import java.util.List;

/**
 * 组织架构服务接口
 */
public interface OrgService {

    // 组织管理
    OrgUnit createOrgUnit(OrgUnitCreateDTO dto);
    OrgUnit updateOrgUnit(Long id, OrgUnitUpdateDTO dto);
    void deleteOrgUnit(Long id);
    OrgUnit getOrgUnit(Long id);
    List<OrgTreeDTO> getOrgTree(String tenantId);
    PageDTO<OrgUnit> queryOrgUnits(OrgUnitQueryDTO query);

    // 岗位管理
    OrgPost createPost(OrgPostCreateDTO dto);
    OrgPost updatePost(Long id, OrgPostUpdateDTO dto);
    void deletePost(Long id);
    OrgPost getPost(Long id);
    List<OrgPost> getPostsByOrg(Long orgId);

    // 组织变更
    OrgChangePreviewDTO previewChange(OrgChangeRequestDTO request);
    List<OrgChangeLogDTO> executeChange(OrgChangeRequestDTO request);
    List<OrgChangeLogDTO> getChangeHistory(Long orgId);

    // 编制管理
    PostQuotaDTO getPostQuota(Long postId);
    void updatePostQuota(Long postId, PostQuotaUpdateDTO dto);
    OrgQuotaSummaryDTO getOrgQuotaSummary(Long orgId);

    // 时态查询
    List<OrgUnit> getOrgSnapshot(String tenantId, String snapshotDate);
}