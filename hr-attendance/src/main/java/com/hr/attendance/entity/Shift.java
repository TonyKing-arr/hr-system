package com.hr.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shifts")
public class Shift extends BaseEntity {
    private String tenantId;
    private String shiftCode;
    private String shiftName;
    private String startTime;
    private String endTime;
    private Integer lateGraceMinutes;
    private Integer earlyGraceMinutes;
    private String restStartTime;
    private String restEndTime;
    private Double workHours;
    private String color;
    private String status;
}