package com.hr.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("attendance_records")
public class AttendanceRecord extends BaseEntity {
    private String tenantId;
    private Long personId;
    private Long shiftId;
    private LocalDate recordDate;
    private LocalDateTime clockInTime;
    private LocalDateTime clockOutTime;
    private String clockInSource;
    private String clockOutSource;
    private String clockInLocation;
    private String clockOutLocation;
    private String status;
}