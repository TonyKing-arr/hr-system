package com.hr.salary.controller;

import com.hr.common.dto.Result;
import com.hr.salary.dto.*;
import com.hr.salary.entity.SalaryResult;
import com.hr.salary.service.SalaryCalculateEngine;
import com.hr.salary.service.SalaryBatchExecutor;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 薪酬核算接口
 */
@RestController
@RequestMapping("/api/v1/salary")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryCalculateEngine calculateEngine;
    private final SalaryBatchExecutor batchExecutor;

    @PostMapping("/calculate/preview")
    public Result<SalaryPreviewDTO> preview(@Valid @RequestBody SalaryCalcRequestDTO request) {
        return Result.success(calculateEngine.preview(request));
    }

    @PostMapping("/calculate")
    public Result<List<SalaryResult>> calculate(@Valid @RequestBody SalaryCalcRequestDTO request) {
        return Result.success(calculateEngine.calculate(request));
    }

    @PostMapping("/batch/start")
    public Result<BatchResultDTO> startBatch(@Valid @RequestBody BatchRequestDTO request) {
        return Result.success(batchExecutor.startBatch(request));
    }

    @GetMapping("/batch/{batchId}/progress")
    public Result<BatchProgressDTO> getBatchProgress(@PathVariable String batchId) {
        return Result.success(batchExecutor.getProgress(batchId));
    }

    @GetMapping("/results/{personId}")
    public Result<List<SalaryResult>> getPersonResults(
            @PathVariable Long personId,
            @RequestParam(required = false) String period) {
        return Result.success(calculateEngine.getPersonResults(personId, period));
    }

    @GetMapping("/results/period/{period}")
    public Result<List<SalaryResult>> getPeriodResults(@PathVariable String period) {
        return Result.success(calculateEngine.getPeriodResults(period));
    }

    @PostMapping("/results/approve")
    public Result<Void> approveResults(@Valid @RequestBody ApprovalRequestDTO request) {
        calculateEngine.approveResults(request);
        return Result.success(null);
    }

    @PostMapping("/payment")
    public Result<Void> processPayment(@Valid @RequestBody PaymentRequestDTO request) {
        calculateEngine.processPayment(request);
        return Result.success(null);
    }

    // ========== 薪资项目配置 ==========

    @GetMapping("/items")
    public Result<?> getSalaryItems(@RequestParam(required = false) String tenantId) {
        return Result.success(calculateEngine.getSalaryItems(tenantId));
    }

    @GetMapping("/groups")
    public Result<?> getSalaryGroups(@RequestParam(required = false) String tenantId) {
        return Result.success(calculateEngine.getSalaryGroups(tenantId));
    }

    // ========== 社保公积金 ==========

    @GetMapping("/social/{personId}")
    public Result<?> getSocialRecords(@PathVariable Long personId) {
        return Result.success(calculateEngine.getSocialRecords(personId));
    }

    // ========== 个税查询 ==========

    @GetMapping("/tax/{personId}")
    public Result<?> getTaxRecords(@PathVariable Long personId,
                                   @RequestParam(required = false) Integer year) {
        return Result.success(calculateEngine.getTaxRecords(personId, year));
    }
}