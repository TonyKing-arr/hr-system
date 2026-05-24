package com.hr.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.attendance.entity.MonthlyAttendance;
import com.hr.attendance.mapper.MonthlyAttendanceMapper;
import com.hr.attendance.service.MonthlyAttendanceLockService;
import com.hr.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MonthlyAttendanceLockServiceImpl implements MonthlyAttendanceLockService {

    private final MonthlyAttendanceMapper monthlyAttendanceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lockMonthlyAttendance(String tenantId, String yearMonth) {
        List<MonthlyAttendance> records = monthlyAttendanceMapper.selectList(
                new LambdaQueryWrapper<MonthlyAttendance>()
                        .eq(MonthlyAttendance::getTenantId, tenantId)
                        .eq(MonthlyAttendance::getYearMonth, yearMonth));

        if (records.isEmpty()) {
            throw new BusinessException("该月份无考勤数据，无法锁定");
        }

        for (MonthlyAttendance record : records) {
            if ("LOCKED".equals(record.getLockStatus())) continue;
            record.setLockStatus("LOCKED");
            record.setLockTime(LocalDateTime.now().toString());
            monthlyAttendanceMapper.updateById(record);
        }

        log.info("月考勤锁定: tenantId={}, yearMonth={}, recordCount={}", tenantId, yearMonth, records.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockMonthlyAttendance(String tenantId, String yearMonth, String reason) {
        List<MonthlyAttendance> records = monthlyAttendanceMapper.selectList(
                new LambdaQueryWrapper<MonthlyAttendance>()
                        .eq(MonthlyAttendance::getTenantId, tenantId)
                        .eq(MonthlyAttendance::getYearMonth, yearMonth));

        for (MonthlyAttendance record : records) {
            record.setLockStatus("UNLOCKED");
            monthlyAttendanceMapper.updateById(record);
        }

        log.info("月考勤解锁: tenantId={}, yearMonth={}, reason={}", tenantId, yearMonth, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishToSalary(String tenantId, String yearMonth) {
        List<MonthlyAttendance> records = monthlyAttendanceMapper.selectList(
                new LambdaQueryWrapper<MonthlyAttendance>()
                        .eq(MonthlyAttendance::getTenantId, tenantId)
                        .eq(MonthlyAttendance::getYearMonth, yearMonth)
                        .eq(MonthlyAttendance::getLockStatus, "LOCKED"));

        if (records.isEmpty()) {
            throw new BusinessException("月考勤尚未锁定，无法推送薪酬");
        }

        log.info("考勤数据推送薪酬: tenantId={}, yearMonth={}, recordCount={}",
                tenantId, yearMonth, records.size());
    }

    @Override
    public boolean isLocked(String tenantId, String yearMonth) {
        Long lockedCount = monthlyAttendanceMapper.selectCount(
                new LambdaQueryWrapper<MonthlyAttendance>()
                        .eq(MonthlyAttendance::getTenantId, tenantId)
                        .eq(MonthlyAttendance::getYearMonth, yearMonth)
                        .eq(MonthlyAttendance::getLockStatus, "LOCKED"));
        return lockedCount > 0;
    }
}