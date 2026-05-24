package com.hr.training.controller;

import com.hr.training.dto.*;
import com.hr.training.service.ReportService;
import com.hr.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "报表管理", description = "报表管理接口")
@RestController
@RequestMapping("/api/v1/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @Operation(summary = "报表定义列表")
    @GetMapping("/definitions")
    public Result<List<ReportDefinitionDTO>> listReportDefinitions() {
        return Result.success(reportService.listReportDefinitions());
    }

    @Operation(summary = "报表定义详情")
    @GetMapping("/definition/{reportCode}")
    public Result<ReportDefinitionDTO> getReportDefinition(@PathVariable String reportCode) {
        return Result.success(reportService.getReportDefinition(reportCode));
    }

    @Operation(summary = "执行报表")
    @PostMapping("/execute")
    public Result<String> executeReport(@RequestBody ReportExecuteDTO dto) {
        return Result.success(reportService.executeReport(dto));
    }

    @Operation(summary = "获取报表结果")
    @GetMapping("/result/{executionId}")
    public Result<ReportResultDTO> getReportResult(@PathVariable String executionId) {
        return Result.success(reportService.getReportResult(executionId));
    }

    @Operation(summary = "报表执行历史")
    @GetMapping("/executions/{reportCode}")
    public Result<List<ReportExecutionDTO>> getReportExecutions(@PathVariable String reportCode) {
        return Result.success(reportService.getReportExecutions(reportCode));
    }

    @Operation(summary = "定时报表")
    @PostMapping("/schedule/{reportCode}")
    public Result<Void> scheduleReport(@PathVariable String reportCode, @RequestParam String cron) {
        reportService.scheduleReport(reportCode, cron);
        return Result.success();
    }
}