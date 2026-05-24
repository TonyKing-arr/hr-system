package com.hr.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_records")
public class ApprovalRecord extends BaseEntity {
    private String tenantId;
    private Long instanceId;
    private Long nodeId;
    private String nodeKey;
    private String nodeName;
    private String approverId;
    private String approverName;
    private String action;
    private String comment;
    private LocalDateTime approveTime;
    private Long durationMs;
    private String actionSource;
    private String delegateFrom;
    private String addSignType;
    private String addSignReason;
}