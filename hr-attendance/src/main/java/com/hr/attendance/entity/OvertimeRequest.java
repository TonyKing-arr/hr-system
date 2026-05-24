package com.hr.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("overtime_requests")
public class OvertimeRequest extends BaseEntity {
    private String tenantId;
    private String overtimeNo;
    private Long personId;
    private LocalDate overtimeDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double overtimeHours;
    private String overtimeType;
    private String reason;
    private String approvalId;
    private String approvalStatus;
    private String status;
}