package com.hr.attendance.service;

public interface MonthlyAttendanceLockService {
    void lockMonthlyAttendance(String tenantId, String yearMonth);
    void unlockMonthlyAttendance(String tenantId, String yearMonth, String reason);
    void publishToSalary(String tenantId, String yearMonth);
    boolean isLocked(String tenantId, String yearMonth);
}