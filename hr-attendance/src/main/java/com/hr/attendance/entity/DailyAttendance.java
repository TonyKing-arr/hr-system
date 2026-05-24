package com.hr.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("daily_attendances")
public class DailyAttendance extends BaseEntity {
    private String tenantId;
    private Long personId;
    private Long shiftId;
    private LocalDate recordDate;
    private String clockInStatus;
    private String clockOutStatus;
    private Double actualWorkHours;
    private Double overtimeHours;
    private String leaveType;
    private Double leaveHours;
    private String dailyResult;
}