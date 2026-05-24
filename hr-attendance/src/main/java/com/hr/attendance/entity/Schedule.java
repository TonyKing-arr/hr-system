package com.hr.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("schedules")
public class Schedule extends BaseEntity {
    private String tenantId;
    private Long personId;
    private Long shiftId;
    private Long orgId;
    private LocalDate scheduleDate;
    private String scheduleType;
    private String scheduleStatus;
}