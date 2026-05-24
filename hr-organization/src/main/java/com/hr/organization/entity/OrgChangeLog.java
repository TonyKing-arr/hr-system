package com.hr.organization.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 组织变更日志
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("org_change_logs")
public class OrgChangeLog extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID */
    private String tenantId;

    /** 变更类型：CREATE/MODIFY/MERGE/SPLIT/DISSOLVE */
    private String changeType;

    /** 变更对象类型：ORG/POST/RELATION */
    private String targetType;

    /** 变更对象ID */
    private Long targetId;

    /** 变更前快照（JSON） */
    private String beforeSnapshot;

    /** 变更后快照（JSON） */
    private String afterSnapshot;

    /** 变更原因 */
    private String changeReason;

    /** 变更生效日期 */
    private LocalDate changeDate;

    /** 审批单ID */
    private Long approvalId;

    /** 操作人ID */
    private Long operatorId;

    /** 操作时间 */
    private LocalDateTime operateTime;
}