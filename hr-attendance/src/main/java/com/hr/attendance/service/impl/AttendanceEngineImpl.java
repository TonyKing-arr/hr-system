package com.hr.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.attendance.dto.AttendanceCalcRequest;
import com.hr.attendance.dto.AttendanceCalcResult;
import com.hr.attendance.entity.*;
import com.hr.attendance.mapper.*;
import com.hr.attendance.service.AttendanceEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceEngineImpl implements AttendanceEngine {

    private final AttendanceRecordMapper attendanceRecordMapper;
    private final DailyAttendanceMapper dailyAttendanceMapper;
    private final MonthlyAttendanceMapper monthlyAttendanceMapper;
    private final ScheduleMapper scheduleMapper;
    private final ShiftMapper shiftMapper;

    @Override
    public List<AttendanceCalcResult> calculateDaily(List<AttendanceCalcRequest> requests) {
        List<AttendanceCalcResult> results = new ArrayList<>();
        for (AttendanceCalcRequest req : requests) {
            DailyAttendance daily = new DailyAttendance();
            daily.setTenantId(req.getTenantId());
            daily.setPersonId(req.getPersonId());
            daily.setShiftId(req.getShiftId());
            daily.setRecordDate(req.getRecordDate());

            // 获取打卡记录
            List<AttendanceRecord> records = attendanceRecordMapper.selectList(
                    new LambdaQueryWrapper<AttendanceRecord>()
                            .eq(AttendanceRecord::getPersonId, req.getPersonId())
                            .eq(AttendanceRecord::getRecordDate, req.getRecordDate()));

            if (records.isEmpty()) {
                daily.setDailyResult("ABSENT");
                daily.setActualWorkHours(0.0);
            } else {
                AttendanceRecord first = records.get(0);
                AttendanceRecord last = records.get(records.size() - 1);
                daily.setClockInStatus("NORMAL");
                daily.setClockOutStatus("NORMAL");

                if (first.getClockInTime() != null && last.getClockOutTime() != null) {
                    long minutes = ChronoUnit.MINUTES.between(first.getClockInTime(), last.getClockOutTime());
                    daily.setActualWorkHours(minutes / 60.0);
                }
                daily.setDailyResult("NORMAL");

                // 检查迟到/早退
                Shift shift = shiftMapper.selectById(req.getShiftId());
                if (shift != null && first.getClockInTime() != null) {
                    LocalDateTime shiftStart = LocalDateTime.of(req.getRecordDate(),
                            java.time.LocalTime.parse(shift.getStartTime()));
                    if (first.getClockInTime().isAfter(shiftStart.plusMinutes(shift.getLateGraceMinutes()))) {
                        daily.setDailyResult("LATE");
                    }
                }
            }

            dailyAttendanceMapper.insert(daily);

            AttendanceCalcResult result = new AttendanceCalcResult();
            result.setPersonId(req.getPersonId());
            result.setRecordDate(req.getRecordDate());
            result.setDailyResult(daily.getDailyResult());
            result.setActualWorkHours(daily.getActualWorkHours());
            result.setOvertimeHours(daily.getOvertimeHours());
            results.add(result);
        }
        return results;
    }

    @Override
    public void calculateMonthly(String tenantId, String yearMonth) {
        // 汇总当月 DailyAttendance 数据生成 MonthlyAttendance
        LocalDate firstDay = LocalDate.parse(yearMonth + "-01");
        LocalDate lastDay = firstDay.plusMonths(1).minusDays(1);

        List<DailyAttendance> dailies = dailyAttendanceMapper.selectList(
                new LambdaQueryWrapper<DailyAttendance>()
                        .eq(DailyAttendance::getTenantId, tenantId)
                        .between(DailyAttendance::getRecordDate, firstDay, lastDay));

        // 按人员分组汇总
        java.util.Map<Long, List<DailyAttendance>> personDailyMap = new java.util.LinkedHashMap<>();
        for (DailyAttendance d : dailies) {
            personDailyMap.computeIfAbsent(d.getPersonId(), k -> new ArrayList<>()).add(d);
        }

        for (java.util.Map.Entry<Long, List<DailyAttendance>> entry : personDailyMap.entrySet()) {
            Long personId = entry.getKey();
            List<DailyAttendance> personDailies = entry.getValue();

            MonthlyAttendance monthly = new MonthlyAttendance();
            monthly.setTenantId(tenantId);
            monthly.setPersonId(personId);
            monthly.setYearMonth(yearMonth);
            monthly.setShouldWorkDays((double) java.time.DayOfWeek.MONDAY.plus(4).getValue());

            double actualDays = 0, lateCount = 0, earlyCount = 0, absenceDays = 0;
            double overtimeHours = 0, leaveDays = 0;

            for (DailyAttendance d : personDailies) {
                switch (d.getDailyResult()) {
                    case "NORMAL" -> actualDays++;
                    case "LATE" -> { actualDays++; lateCount++; }
                    case "EARLY" -> { actualDays++; earlyCount++; }
                    case "ABSENT" -> absenceDays++;
                    case "LEAVE" -> leaveDays += d.getLeaveHours() != null ? d.getLeaveHours() / 8.0 : 0;
                }
                if (d.getOvertimeHours() != null) overtimeHours += d.getOvertimeHours();
            }

            monthly.setActualWorkDays(actualDays);
            monthly.setLateCount(lateCount);
            monthly.setEarlyCount(earlyCount);
            monthly.setAbsenceDays(absenceDays);
            monthly.setOvertimeHours(overtimeHours);
            monthly.setLeaveDays(leaveDays);
            monthly.setLockStatus("UNLOCKED");

            monthlyAttendanceMapper.insert(monthly);
        }

        log.info("月考勤汇总完成: tenantId={}, yearMonth={}, personCount={}",
                tenantId, yearMonth, personDailyMap.size());
    }

    @Override
    public void recalculate(String tenantId, Long personId, String dateFrom, String dateTo) {
        LocalDate from = LocalDate.parse(dateFrom);
        LocalDate to = LocalDate.parse(dateTo);
        List<DailyAttendance> dailies = dailyAttendanceMapper.selectList(
                new LambdaQueryWrapper<DailyAttendance>()
                        .eq(DailyAttendance::getTenantId, tenantId)
                        .eq(DailyAttendance::getPersonId, personId)
                        .between(DailyAttendance::getRecordDate, from, to));
        dailyAttendanceMapper.deleteBatchIds(dailies.stream().map(DailyAttendance::getId).toList());
        log.info("已清除重新计算范围数据: personId={}, dateFrom={}, dateTo={}", personId, dateFrom, dateTo);
    }
}