package com.hr.attendance.controller;

import com.hr.attendance.dto.*;
import com.hr.attendance.service.*;
import com.hr.common.dto.PageDTO;
import com.hr.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "考勤排班", description = "考勤管理接口")
@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceEngine attendanceEngine;
    private final ScheduleService scheduleService;
    private final LeaveService leaveService;
    private final OvertimeService overtimeService;
    private final MonthlyAttendanceLockService lockService;

    @Operation(summary = "日考勤计算")
    @PostMapping("/calculate/daily")
    public Result<List<AttendanceCalcResult>> calculateDaily(@RequestBody List<AttendanceCalcRequest> requests) {
        return Result.success(attendanceEngine.calculateDaily(requests));
    }

    @Operation(summary = "月考勤汇总")
    @PostMapping("/calculate/monthly")
    public Result<Void> calculateMonthly(@RequestParam String tenantId, @RequestParam String yearMonth) {
        attendanceEngine.calculateMonthly(tenantId, yearMonth);
        return Result.success();
    }

    @Operation(summary = "重新计算")
    @PostMapping("/recalculate")
    public Result<Void> recalculate(@RequestParam String tenantId, @RequestParam Long personId,
                                     @RequestParam String dateFrom, @RequestParam String dateTo) {
        attendanceEngine.recalculate(tenantId, personId, dateFrom, dateTo);
        return Result.success();
    }

    @Operation(summary = "生成排班")
    @PostMapping("/schedule/generate")
    public Result<List<ScheduleResult>> generateSchedule(@RequestBody ScheduleRequest request) {
        return Result.success(scheduleService.generateSchedule(request));
    }

    @Operation(summary = "调整排班")
    @PutMapping("/schedule/adjust/{scheduleId}")
    public Result<Void> adjustSchedule(@PathVariable Long scheduleId, @RequestBody ScheduleRequest.Adjustment adjustment) {
        adjustment.setScheduleId(scheduleId);
        scheduleService.adjustSchedule(scheduleId, adjustment);
        return Result.success();
    }

    @Operation(summary = "申请请假")
    @PostMapping("/leave/apply")
    public Result<String> applyLeave(@RequestBody LeaveApplicationDTO dto) {
        return Result.success(leaveService.applyLeave(dto));
    }

    @Operation(summary = "审批请假")
    @PutMapping("/leave/approve/{leaveNo}")
    public Result<Void> approveLeave(@PathVariable String leaveNo,
                                      @RequestParam String result, @RequestParam String comment) {
        leaveService.approveLeave(leaveNo, result, comment);
        return Result.success();
    }

    @Operation(summary = "查询假期余额")
    @GetMapping("/leave/balance/{personId}")
    public Result<List<LeaveBalanceDTO>> queryLeaveBalance(@PathVariable Long personId, @RequestParam String year) {
        return Result.success(leaveService.queryLeaveBalance(personId, year));
    }

    @Operation(summary = "申请加班")
    @PostMapping("/overtime/apply")
    public Result<String> applyOvertime(@RequestBody OvertimeApplicationDTO dto) {
        return Result.success(overtimeService.applyOvertime(dto));
    }

    @Operation(summary = "审批加班")
    @PutMapping("/overtime/approve/{overtimeNo}")
    public Result<Void> approveOvertime(@PathVariable String overtimeNo,
                                         @RequestParam String result, @RequestParam String comment) {
        overtimeService.approveOvertime(overtimeNo, result, comment);
        return Result.success();
    }

    @Operation(summary = "锁定月考勤")
    @PostMapping("/lock")
    public Result<Void> lockAttendance(@RequestParam String tenantId, @RequestParam String yearMonth) {
        lockService.lockMonthlyAttendance(tenantId, yearMonth);
        return Result.success();
    }

    @Operation(summary = "推送薪酬")
    @PostMapping("/publish/salary")
    public Result<Void> publishToSalary(@RequestParam String tenantId, @RequestParam String yearMonth) {
        lockService.publishToSalary(tenantId, yearMonth);
        return Result.success();
    }
}