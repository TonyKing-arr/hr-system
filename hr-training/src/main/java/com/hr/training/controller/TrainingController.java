package com.hr.training.controller;

import com.hr.training.dto.*;
import com.hr.training.service.*;
import com.hr.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "培训管理", description = "培训管理接口")
@RestController
@RequestMapping("/api/v1/training")
@RequiredArgsConstructor
public class TrainingController {

    private final CourseService courseService;
    private final CreditService creditService;
    private final TalentReviewService talentReviewService;
    private final SuccessionService successionService;

    @Operation(summary = "创建课程")
    @PostMapping("/course/create")
    public Result<String> createCourse(@RequestBody CourseCreateDTO dto) {
        return Result.success(courseService.createCourse(dto));
    }

    @Operation(summary = "课程列表")
    @PostMapping("/course/list")
    public Result<List<CourseDTO>> listCourses(@RequestBody CourseQueryDTO query) {
        return Result.success(courseService.listCourses(query));
    }

    @Operation(summary = "课程详情")
    @GetMapping("/course/{courseCode}")
    public Result<CourseDetailDTO> getCourseDetail(@PathVariable String courseCode) {
        return Result.success(courseService.getCourseDetail(courseCode));
    }

    @Operation(summary = "报名课程")
    @PostMapping("/course/{courseCode}/enroll")
    public Result<String> enrollCourse(@PathVariable String courseCode, @RequestParam Long personId) {
        return Result.success(courseService.enrollCourse(courseCode, personId));
    }

    @Operation(summary = "授予学分")
    @PostMapping("/credit/grant")
    public Result<Void> grantCredit(@RequestBody CreditRecordDTO dto) {
        creditService.grantCredit(dto);
        return Result.success();
    }

    @Operation(summary = "个人学分查询")
    @GetMapping("/credit/person/{personId}")
    public Result<List<CreditRecordDTO>> getPersonCredits(@PathVariable Long personId, @RequestParam Integer year) {
        return Result.success(creditService.getPersonCredits(personId, year));
    }

    @Operation(summary = "启动人才盘点")
    @PostMapping("/talent/start")
    public Result<String> startTalentReview(@RequestBody TalentReviewStartDTO dto) {
        return Result.success(talentReviewService.startTalentReview(dto));
    }

    @Operation(summary = "提交人才盘点")
    @PostMapping("/talent/submit")
    public Result<Void> submitTalentReview(@RequestBody TalentReviewSubmitDTO dto) {
        talentReviewService.submitTalentReview(dto);
        return Result.success();
    }

    @Operation(summary = "获取九宫格")
    @GetMapping("/talent/matrix/{reviewId}")
    public Result<List<TalentMatrixDTO>> getTalentMatrix(@PathVariable String reviewId) {
        return Result.success(talentReviewService.getTalentMatrix(reviewId));
    }

    @Operation(summary = "创建继任计划")
    @PostMapping("/succession/create")
    public Result<String> createSuccessionPlan(@RequestBody SuccessionPlanCreateDTO dto) {
        return Result.success(successionService.createSuccessionPlan(dto));
    }

    @Operation(summary = "继任计划列表")
    @PostMapping("/succession/list")
    public Result<List<SuccessionPlanDTO>> listSuccessionPlans(@RequestBody SuccessionPlanQueryDTO query) {
        return Result.success(successionService.listSuccessionPlans(query));
    }

    @Operation(summary = "继任计划详情")
    @GetMapping("/succession/{planNo}")
    public Result<SuccessionPlanDetailDTO> getSuccessionPlanDetail(@PathVariable String planNo) {
        return Result.success(successionService.getSuccessionPlanDetail(planNo));
    }

    @Operation(summary = "添加继任候选人")
    @PostMapping("/succession/{planNo}/add-candidate")
    public Result<Void> addCandidate(@PathVariable String planNo, @RequestBody CandidateAddDTO dto) {
        successionService.addCandidate(planNo, dto);
        return Result.success();
    }
}