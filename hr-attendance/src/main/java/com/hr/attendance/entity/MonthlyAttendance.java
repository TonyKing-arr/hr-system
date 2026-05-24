package com.hr.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("monthly_attendances")
public class MonthlyAttendance extends BaseEntity {
    private String tenantId;
    private Long personId;
    private String yearMonth;
    private Double shouldWorkDays;
    private Double actualWorkDays;
    private Double lateCount;
    private Double earlyCount;
    private Double absenceDays;
    private Double overtimeHours;
    private Double leaveDays;
    private Double annualLeaveRemaining;
    private Double sickLeaveDays;
    private String lockStatus;
    private String lockTime;
}