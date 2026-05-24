package com.hr.organization.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 岗位（时态表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("org_posts")
public class OrgPost extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID */
    private String tenantId;

    /** 岗位编码 */
    private String postCode;

    /** 岗位名称 */
    private String postName;

    /** 所属组织ID */
    private Long orgId;

    /** 岗位序列：M/P/A/T */
    private String postCategory;

    /** 岗位层级 */
    private String postLevel;

    /** 岗位职级范围：P6-P8 */
    private String gradeRange;

    /** 标准编制数 */
    private Integer standardQuota;

    /** 岗位职责描述 */
    private String responsibility;

    /** 岗位资格要求 */
    private String qualification;

    /** 岗位状态 */
    private String status;

    /** 生效日期 */
    private LocalDate effectiveDate;

    /** 失效日期 */
    private LocalDate expiryDate;

    /** 是否当前版本 */
    private Integer isCurrent;
}