package com.hr.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("workflow_instances")
public class WorkflowInstance extends BaseEntity {
    private String tenantId;
    private Long definitionId;
    private String processKey;
    private String instanceNo;
    private String businessKey;
    private String businessType;
    private String title;
    private String initiatorId;
    private String initiatorName;
    private String currentNode;
    private String currentApprovers;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long durationMs;
    private String status;
    private String variablesJson;
    private String suspendReason;
    private String cancelReason;
}