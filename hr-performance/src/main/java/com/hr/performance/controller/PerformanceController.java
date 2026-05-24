package com.hr.performance.controller;

import com.hr.performance.dto.*;
import com.hr.performance.service.*;
import com.hr.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "绩效管理", description = "绩效管理接口")
@RestController
@RequestMapping("/api/v1/performance")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService performanceService;
    private final ForceDistributionService forceDistributionService;
    private final CalibrationService calibrationService;
    private final ResultApplicationService resultApplicationService;

    @Operation(summary = "创建绩效计划")
    @PostMapping("/plan/create")
    public Result<String> createPlan(@RequestBody PerformancePlanCreateDTO dto) {
        return Result.success(performanceService.createPlan(dto));
    }

    @Operation(summary = "发布绩效计划")
    @PutMapping("/plan/{planNo}/publish")
    public Result<Void> publishPlan(@PathVariable String planNo) {
        performanceService.publishPlan(planNo);
        return Result.success();
    }

    @Operation(summary = "关闭绩效计划")
    @PutMapping("/plan/{planNo}/close")
    public Result<Void> closePlan(@PathVariable String planNo) {
        performanceService.closePlan(planNo);
        return Result.success();
    }

    @Operation(summary = "查询绩效计划列表")
    @PostMapping("/plan/list")
    public Result<List<PerformancePlanDTO>> listPlans(@RequestBody PerformancePlanQueryDTO query) {
        return Result.success(performanceService.listPlans(query));
    }

    @Operation(summary = "分配KPI指标")
    @PostMapping("/plan/{planNo}/assign-kpi")
    public Result<Void> assignKpi(@PathVariable String planNo, @RequestBody KpiAssignmentDTO dto) {
        performanceService.assignKpi(planNo, dto);
        return Result.success();
    }

    @Operation(summary = "提交自评")
    @PostMapping("/assessment/self")
    public Result<AssessmentResultDTO> submitSelfAssessment(@RequestBody SelfAssessmentDTO dto) {
        return Result.success(performanceService.submitSelfAssessment(dto));
    }

    @Operation(summary = "提交经理评价")
    @PostMapping("/assessment/manager")
    public Result<AssessmentResultDTO> submitManagerAssessment(@RequestBody ManagerAssessmentDTO dto) {
        return Result.success(performanceService.submitManagerAssessment(dto));
    }

    @Operation(summary = "获取个人考核结果")
    @GetMapping("/assessment/result")
    public Result<AssessmentResultDTO> getAssessmentResult(@RequestParam String planNo, @RequestParam Long personId) {
        return Result.success(performanceService.getAssessmentResult(planNo, personId));
    }

    @Operation(summary = "强制分布计算")
    @PostMapping("/distribution/calculate")
    public Result<ForceDistributionResult> calculateDistribution(@RequestParam String planNo,
                                                                 @RequestParam String distributionRule) {
        return Result.success(forceDistributionService.calculateDistribution(planNo, distributionRule));
    }

    @Operation(summary = "创建校准会议")
    @PostMapping("/calibration/create")
    public Result<String> createCalibration(@RequestBody CalibrationCreateDTO dto) {
        return Result.success(calibrationService.createCalibration(dto));
    }

    @Operation(summary = "提交校准投票")
    @PostMapping("/calibration/vote")
    public Result<Void> submitCalibrationVote(@RequestBody CalibrationVoteDTO dto) {
        calibrationService.submitCalibrationVote(dto);
        return Result.success();
    }

    @Operation(summary = "申请结果应用")
    @PostMapping("/result/apply")
    public Result<String> applyResult(@RequestBody ResultApplicationDTO dto) {
        return Result.success(resultApplicationService.applyResult(dto));
    }

    @Operation(summary = "审批结果应用")
    @PutMapping("/result/approve/{applicationId}")
    public Result<Void> approveApplication(@PathVariable String applicationId,
                                            @RequestParam String result, @RequestParam String comment) {
        resultApplicationService.approveApplication(applicationId, result, comment);
        return Result.success();
    }
}