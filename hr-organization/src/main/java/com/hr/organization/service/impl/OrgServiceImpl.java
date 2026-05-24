package com.hr.organization.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.common.dto.PageDTO;
import com.hr.common.exception.BusinessException;
import com.hr.organization.dto.*;
import com.hr.organization.entity.OrgPost;
import com.hr.organization.entity.OrgPostQuota;
import com.hr.organization.entity.OrgUnit;
import com.hr.organization.mapper.OrgPostMapper;
import com.hr.organization.mapper.OrgPostQuotaMapper;
import com.hr.organization.mapper.OrgUnitMapper;
import com.hr.organization.service.OrgChangeEngine;
import com.hr.organization.service.OrgService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 组织架构服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrgServiceImpl implements OrgService {

    private final OrgUnitMapper orgUnitMapper;
    private final OrgPostMapper orgPostMapper;
    private final OrgPostQuotaMapper orgPostQuotaMapper;
    private final OrgChangeEngine orgChangeEngine;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrgUnit createOrgUnit(OrgUnitCreateDTO dto) {
        OrgUnit unit = new OrgUnit();
        BeanUtils.copyProperties(dto, unit);
        unit.setStatus("ACTIVE");
        unit.setIsCurrent(1);
        unit.setEffectiveDate(dto.getEffectiveDate() != null ? dto.getEffectiveDate() : LocalDate.now());
        unit.setExpiryDate(LocalDate.of(9999, 12, 31));
        orgUnitMapper.insert(unit);
        log.info("创建组织单元: code={}, name={}", unit.getOrgCode(), unit.getOrgName());
        return unit;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrgUnit updateOrgUnit(Long id, OrgUnitUpdateDTO dto) {
        OrgUnit existing = orgUnitMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("组织单元不存在");
        }
        // 将当前版本置为历史
        existing.setIsCurrent(0);
        existing.setExpiryDate(LocalDate.now().minusDays(1));
        orgUnitMapper.updateById(existing);

        // 创建新版本
        OrgUnit newVersion = new OrgUnit();
        BeanUtils.copyProperties(existing, newVersion, "id", "createTime", "updateTime");
        BeanUtils.copyProperties(dto, newVersion);
        newVersion.setId(null);
        newVersion.setIsCurrent(1);
        newVersion.setEffectiveDate(LocalDate.now());
        newVersion.setExpiryDate(LocalDate.of(9999, 12, 31));
        orgUnitMapper.insert(newVersion);

        log.info("更新组织单元: id={}, name={}", id, newVersion.getOrgName());
        return newVersion;
    }

    @Override
    public void deleteOrgUnit(Long id) {
        OrgUnit unit = orgUnitMapper.selectById(id);
        if (unit == null) {
            throw new BusinessException("组织单元不存在");
        }
        Long childCount = orgUnitMapper.selectCount(
                new LambdaQueryWrapper<OrgUnit>()
                        .eq(OrgUnit::getParentId, id)
                        .eq(OrgUnit::getIsCurrent, 1));
        if (childCount > 0) {
            throw new BusinessException("该组织下存在子组织，无法删除");
        }
        orgUnitMapper.deleteById(id);
        log.info("删除组织单元: id={}", id);
    }

    @Override
    public OrgUnit getOrgUnit(Long id) {
        OrgUnit unit = orgUnitMapper.selectById(id);
        if (unit == null) {
            throw new BusinessException("组织单元不存在");
        }
        return unit;
    }

    @Override
    public List<OrgTreeDTO> getOrgTree(String tenantId) {
        List<OrgUnit> units = orgUnitMapper.selectList(
                new LambdaQueryWrapper<OrgUnit>()
                        .eq(OrgUnit::getIsCurrent, 1)
                        .eq(OrgUnit::getIsDeleted, 0)
                        .eq(tenantId != null, OrgUnit::getTenantId, tenantId));
        return buildTree(units, null);
    }

    private List<OrgTreeDTO> buildTree(List<OrgUnit> allUnits, Long parentId) {
        return allUnits.stream()
                .filter(u -> (parentId == null && u.getParentId() == null)
                        || (parentId != null && parentId.equals(u.getParentId())))
                .map(u -> {
                    OrgTreeDTO node = new OrgTreeDTO();
                    BeanUtils.copyProperties(u, node);
                    node.setChildren(buildTree(allUnits, u.getId()));
                    return node;
                })
                .collect(Collectors.toList());
    }

    @Override
    public PageDTO<OrgUnit> queryOrgUnits(OrgUnitQueryDTO query) {
        LambdaQueryWrapper<OrgUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrgUnit::getIsCurrent, 1)
                .eq(query.getTenantId() != null, OrgUnit::getTenantId, query.getTenantId())
                .eq(query.getOrgType() != null, OrgUnit::getOrgType, query.getOrgType())
                .eq(query.getStatus() != null, OrgUnit::getStatus, query.getStatus())
                .like(query.getOrgName() != null, OrgUnit::getOrgName, query.getOrgName())
                .orderByAsc(OrgUnit::getSortOrder);

        Page<OrgUnit> page = new Page<>(query.getCurrent(), query.getSize());
        Page<OrgUnit> result = orgUnitMapper.selectPage(page, wrapper);
        return PageDTO.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    // ========== 岗位管理 ==========

    @Override
    public OrgPost createPost(OrgPostCreateDTO dto) {
        OrgPost post = new OrgPost();
        BeanUtils.copyProperties(dto, post);
        post.setStatus("ACTIVE");
        post.setIsCurrent(1);
        post.setEffectiveDate(LocalDate.now());
        post.setExpiryDate(LocalDate.of(9999, 12, 31));
        orgPostMapper.insert(post);
        return post;
    }

    @Override
    public OrgPost updatePost(Long id, OrgPostUpdateDTO dto) {
        OrgPost post = orgPostMapper.selectById(id);
        if (post == null) throw new BusinessException("岗位不存在");
        BeanUtils.copyProperties(dto, post);
        orgPostMapper.updateById(post);
        return post;
    }

    @Override
    public void deletePost(Long id) {
        orgPostMapper.deleteById(id);
    }

    @Override
    public OrgPost getPost(Long id) {
        return orgPostMapper.selectById(id);
    }

    @Override
    public List<OrgPost> getPostsByOrg(Long orgId) {
        return orgPostMapper.selectList(
                new LambdaQueryWrapper<OrgPost>()
                        .eq(OrgPost::getOrgId, orgId)
                        .eq(OrgPost::getIsCurrent, 1));
    }

    @Override
    public OrgChangePreviewDTO previewChange(OrgChangeRequestDTO request) {
        return orgChangeEngine.preview(request);
    }

    @Override
    public List<OrgChangeLogDTO> executeChange(OrgChangeRequestDTO request) {
        return orgChangeEngine.execute(request);
    }

    @Override
    public List<OrgChangeLogDTO> getChangeHistory(Long orgId) {
        return orgChangeEngine.getHistory(orgId);
    }

    @Override
    public PostQuotaDTO getPostQuota(Long postId) {
        OrgPostQuota quota = orgPostQuotaMapper.selectOne(
                new LambdaQueryWrapper<OrgPostQuota>().eq(OrgPostQuota::getPostId, postId));
        PostQuotaDTO dto = new PostQuotaDTO();
        dto.setPostId(postId);
        if (quota != null) {
            dto.setPlanQuota(quota.getPlanQuota() != null ? quota.getPlanQuota() : 0);
            dto.setActualCount(quota.getActualCount() != null ? quota.getActualCount() : 0);
            dto.setVacancyCount(quota.getVacancyCount() != null ? quota.getVacancyCount() : 0);
        } else {
            dto.setPlanQuota(1);
            dto.setActualCount(0);
            dto.setVacancyCount(1);
        }
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePostQuota(Long postId, PostQuotaUpdateDTO dto) {
        OrgPostQuota quota = orgPostQuotaMapper.selectOne(
                new LambdaQueryWrapper<OrgPostQuota>().eq(OrgPostQuota::getPostId, postId));
        if (quota == null) {
            quota = new OrgPostQuota();
            quota.setPostId(postId);
            OrgPost post = orgPostMapper.selectById(postId);
            if (post != null) {
                quota.setOrgId(post.getOrgId());
            }
            quota.setPlanQuota(dto.getPlanQuota());
            quota.setActualCount(dto.getActualCount() != null ? dto.getActualCount() : 0);
            quota.setVacancyCount(dto.getPlanQuota() - (dto.getActualCount() != null ? dto.getActualCount() : 0));
            quota.setStatus("ACTIVE");
            orgPostQuotaMapper.insert(quota);
        } else {
            quota.setPlanQuota(dto.getPlanQuota());
            if (dto.getActualCount() != null) {
                quota.setActualCount(dto.getActualCount());
                quota.setVacancyCount(dto.getPlanQuota() - dto.getActualCount());
            }
            orgPostQuotaMapper.updateById(quota);
        }
        log.info("更新岗位编制: postId={}, planQuota={}, actualCount={}",
                postId, dto.getPlanQuota(), dto.getActualCount());
    }

    @Override
    public OrgQuotaSummaryDTO getOrgQuotaSummary(Long orgId) {
        List<OrgPostQuota> quotas = orgPostQuotaMapper.selectList(
                new LambdaQueryWrapper<OrgPostQuota>().eq(OrgPostQuota::getOrgId, orgId));

        int totalPlan = quotas.stream().mapToInt(q -> q.getPlanQuota() != null ? q.getPlanQuota() : 0).sum();
        int totalActual = quotas.stream().mapToInt(q -> q.getActualCount() != null ? q.getActualCount() : 0).sum();
        int totalVacancy = quotas.stream().mapToInt(q -> q.getVacancyCount() != null ? q.getVacancyCount() : 0).sum();

        OrgQuotaSummaryDTO summary = new OrgQuotaSummaryDTO();
        summary.setOrgId(orgId);
        summary.setTotalPlanQuota(totalPlan);
        summary.setTotalActualCount(totalActual);
        summary.setTotalVacancyCount(totalVacancy);
        summary.setQuotaDetails(quotas);
        return summary;
    }

    @Override
    public List<OrgUnit> getOrgSnapshot(String tenantId, String snapshotDate) {
        LocalDate date = LocalDate.parse(snapshotDate);
        return orgUnitMapper.selectList(
                new LambdaQueryWrapper<OrgUnit>()
                        .eq(OrgUnit::getTenantId, tenantId)
                        .le(OrgUnit::getEffectiveDate, date)
                        .ge(OrgUnit::getExpiryDate, date));
    }
}