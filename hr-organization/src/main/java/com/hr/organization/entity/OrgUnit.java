package com.hr.organization.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 组织单元（时态表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("org_units")
public class OrgUnit extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID */
    private String tenantId;

    /** 组织编码 */
    private String orgCode;

    /** 组织名称 */
    private String orgName;

    /** 组织类型：COMPANY/DEPT/CENTER/GROUP */
    private String orgType;

    /** 上级组织ID */
    private Long parentId;

    /** 组织层级 */
    private Integer orgLevel;

    /** 组织全路径 */
    private String fullPath;

    /** 负责人ID */
    private Long managerId;

    /** 编制数 */
    private Integer headcount;

    /** 排序号 */
    private Integer sortOrder;

    /** 组织状态：ACTIVE/INACTIVE/DISSOLVED */
    private String status;

    /** 生效日期 */
    private LocalDate effectiveDate;

    /** 失效日期 */
    private LocalDate expiryDate;

    /** 是否当前版本 */
    private Integer isCurrent;
}