package com.hr.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("approval_nodes")
public class ApprovalNode extends BaseEntity {
    private String tenantId;
    private Long definitionId;
    private String nodeKey;
    private String nodeName;
    private String nodeType;
    private String approveType;
    private String approverExpression;
    private String approverRole;
    private String approverLevel;
    private Integer timeoutHours;
    private String timeoutAction;
    private String autoPassCondition;
    private Integer sortOrder;
    private String conditionExpression;
    private String skipExpression;
    private String status;
}