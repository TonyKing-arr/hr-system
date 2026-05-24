package com.hr.performance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("calibration_records")
public class CalibrationRecord extends BaseEntity {
    private String tenantId;
    private Long planId;
    private String calibrationNo;
    private String calibrationName;
    private String calibrationType;
    private String committeeIds;
    private LocalDate meetingDate;
    private String meetingNotes;
    private String beforeDistribution;
    private String afterDistribution;
    private String status;
}