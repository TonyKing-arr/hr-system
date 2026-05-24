package com.hr.organization.controller;

import com.hr.common.dto.PageDTO;
import com.hr.common.dto.Result;
import com.hr.organization.dto.*;
import com.hr.organization.entity.OrgUnit;
import com.hr.organization.entity.OrgPost;
import com.hr.organization.service.OrgService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 组织架构管理接口
 */
@RestController
@RequestMapping("/api/v1/organization")
@RequiredArgsConstructor
public class OrgController {

    private final OrgService orgService;

    // ========== 组织管理 ==========

    @PostMapping("/units")
    public Result<OrgUnit> createOrgUnit(@Valid @RequestBody OrgUnitCreateDTO dto) {
        return Result.success(orgService.createOrgUnit(dto));
    }

    @PutMapping("/units/{id}")
    public Result<OrgUnit> updateOrgUnit(@PathVariable Long id, @Valid @RequestBody OrgUnitUpdateDTO dto) {
        return Result.success(orgService.updateOrgUnit(id, dto));
    }

    @DeleteMapping("/units/{id}")
    public Result<Void> deleteOrgUnit(@PathVariable Long id) {
        orgService.deleteOrgUnit(id);
        return Result.success(null);
    }

    @GetMapping("/units/{id}")
    public Result<OrgUnit> getOrgUnit(@PathVariable Long id) {
        return Result.success(orgService.getOrgUnit(id));
    }

    @GetMapping("/units/tree")
    public Result<List<OrgTreeDTO>> getOrgTree(
            @RequestParam(required = false) String tenantId) {
        return Result.success(orgService.getOrgTree(tenantId));
    }

    @PostMapping("/units/query")
    public Result<PageDTO<OrgUnit>> queryOrgUnits(@RequestBody OrgUnitQueryDTO query) {
        return Result.success(orgService.queryOrgUnits(query));
    }

    // ========== 岗位管理 ==========

    @PostMapping("/posts")
    public Result<OrgPost> createPost(@Valid @RequestBody OrgPostCreateDTO dto) {
        return Result.success(orgService.createPost(dto));
    }

    @PutMapping("/posts/{id}")
    public Result<OrgPost> updatePost(@PathVariable Long id, @Valid @RequestBody OrgPostUpdateDTO dto) {
        return Result.success(orgService.updatePost(id, dto));
    }

    @DeleteMapping("/posts/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        orgService.deletePost(id);
        return Result.success(null);
    }

    @GetMapping("/posts/{id}")
    public Result<OrgPost> getPost(@PathVariable Long id) {
        return Result.success(orgService.getPost(id));
    }

    @GetMapping("/units/{orgId}/posts")
    public Result<List<OrgPost>> getPostsByOrg(@PathVariable Long orgId) {
        return Result.success(orgService.getPostsByOrg(orgId));
    }

    // ========== 组织变更 ==========

    @PostMapping("/changes/preview")
    public Result<OrgChangePreviewDTO> previewChange(@Valid @RequestBody OrgChangeRequestDTO request) {
        return Result.success(orgService.previewChange(request));
    }

    @PostMapping("/changes/execute")
    public Result<List<OrgChangeLogDTO>> executeChange(@Valid @RequestBody OrgChangeRequestDTO request) {
        return Result.success(orgService.executeChange(request));
    }

    @GetMapping("/changes/{orgId}/history")
    public Result<List<OrgChangeLogDTO>> getChangeHistory(@PathVariable Long orgId) {
        return Result.success(orgService.getChangeHistory(orgId));
    }

    // ========== 编制管理 ==========

    @GetMapping("/posts/{postId}/quota")
    public Result<PostQuotaDTO> getPostQuota(@PathVariable Long postId) {
        return Result.success(orgService.getPostQuota(postId));
    }

    @PutMapping("/posts/{postId}/quota")
    public Result<Void> updatePostQuota(@PathVariable Long postId, @Valid @RequestBody PostQuotaUpdateDTO dto) {
        orgService.updatePostQuota(postId, dto);
        return Result.success(null);
    }

    @GetMapping("/units/{orgId}/quota-summary")
    public Result<OrgQuotaSummaryDTO> getOrgQuotaSummary(@PathVariable Long orgId) {
        return Result.success(orgService.getOrgQuotaSummary(orgId));
    }

    // ========== 时态查询 ==========

    @GetMapping("/snapshot")
    public Result<List<OrgUnit>> getOrgSnapshot(
            @RequestParam String tenantId,
            @RequestParam String snapshotDate) {
        return Result.success(orgService.getOrgSnapshot(tenantId, snapshotDate));
    }
}