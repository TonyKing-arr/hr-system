package com.hr.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("leave_requests")
public class LeaveRequest extends BaseEntity {
    private String tenantId;
    private String leaveNo;
    private Long personId;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalDays;
    private String startPeriod;
    private String endPeriod;
    private String reason;
    private String approvalId;
    private String approvalStatus;
    private LocalDateTime applyTime;
    private String status;
}