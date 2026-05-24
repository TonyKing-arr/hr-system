package com.hr.recruitment.controller;

import com.hr.recruitment.dto.*;
import com.hr.recruitment.service.*;
import com.hr.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "招聘管理", description = "招聘管理接口")
@RestController
@RequestMapping("/api/v1/recruitment")
@RequiredArgsConstructor
public class RecruitmentController {

    private final ResumeService resumeService;
    private final ResumeParserService resumeParserService;
    private final ResumeDedupService resumeDedupService;
    private final InterviewService interviewService;
    private final OfferService offerService;

    @Operation(summary = "导入简历")
    @PostMapping("/resume/import")
    public Result<String> importResume(@RequestBody ResumeImportDTO dto) {
        return Result.success(resumeService.importResume(dto));
    }

    @Operation(summary = "AI简历解析")
    @PostMapping("/resume/parse")
    public Result<ParsedResumeDTO> parseResume(@RequestParam String filePath) {
        return Result.success(resumeParserService.parseResume(filePath));
    }

    @Operation(summary = "搜索简历")
    @PostMapping("/resume/search")
    public Result<List<ResumeSearchDTO>> searchResumes(@RequestBody ResumeSearchRequest request) {
        return Result.success(resumeService.searchResumes(request));
    }

    @Operation(summary = "简历详情")
    @GetMapping("/resume/{resumeNo}")
    public Result<ResumeDetailDTO> getResumeDetail(@PathVariable String resumeNo) {
        return Result.success(resumeService.getResumeDetail(resumeNo));
    }

    @Operation(summary = "简历查重")
    @GetMapping("/resume/{resumeNo}/duplicates")
    public Result<List<String>> findDuplicates(@PathVariable String resumeNo) {
        return Result.success(resumeDedupService.findDuplicatesByResumeNo(resumeNo));
    }

    @Operation(summary = "安排面试")
    @PostMapping("/interview/schedule")
    public Result<String> scheduleInterview(@RequestBody InterviewScheduleDTO dto) {
        return Result.success(interviewService.scheduleInterview(dto));
    }

    @Operation(summary = "录入面试结果")
    @PutMapping("/interview/result")
    public Result<Void> updateInterviewResult(@RequestBody InterviewResultDTO dto) {
        interviewService.updateInterviewResult(dto);
        return Result.success();
    }

    @Operation(summary = "待面试列表")
    @GetMapping("/interview/upcoming/{interviewerId}")
    public Result<List<InterviewDTO>> getUpcomingInterviews(@PathVariable Long interviewerId) {
        return Result.success(interviewService.getUpcomingInterviews(interviewerId));
    }

    @Operation(summary = "创建Offer")
    @PostMapping("/offer/create")
    public Result<String> createOffer(@RequestBody OfferCreateDTO dto) {
        return Result.success(offerService.createOffer(dto));
    }

    @Operation(summary = "审批Offer")
    @PutMapping("/offer/approve/{offerNo}")
    public Result<Void> approveOffer(@PathVariable String offerNo,
                                      @RequestParam String result, @RequestParam String comment) {
        offerService.approveOffer(offerNo, result, comment);
        return Result.success();
    }

    @Operation(summary = "发送Offer")
    @PostMapping("/offer/{offerNo}/send")
    public Result<Void> sendOffer(@PathVariable String offerNo) {
        offerService.sendOffer(offerNo);
        return Result.success();
    }

    @Operation(summary = "接受Offer")
    @PutMapping("/offer/{offerNo}/accept")
    public Result<Void> acceptOffer(@PathVariable String offerNo, @RequestBody OfferAcceptDTO dto) {
        dto.setOfferNo(offerNo);
        offerService.acceptOffer(offerNo, dto);
        return Result.success();
    }

    @Operation(summary = "触发入职流程")
    @PostMapping("/offer/{offerNo}/onboarding")
    public Result<String> triggerOnboarding(@PathVariable String offerNo) {
        return Result.success(offerService.triggerOnboarding(offerNo));
    }
}