package com.hr.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("workflow_definitions")
public class WorkflowDefinition extends BaseEntity {
    private String tenantId;
    private String processKey;
    private String processName;
    private String processCategory;
    private String processDescription;
    private String bpmnXml;
    private Integer version;
    private Integer isLatest;
    private LocalDateTime deployTime;
    private String formConfig;
    private String businessKeyPrefix;
    private String processType;
    private String status;
}