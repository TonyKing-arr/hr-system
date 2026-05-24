package com.hr.organization.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 汇报关系（时态表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("org_relations")
public class OrgRelation extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID */
    private String tenantId;

    /** 人员ID */
    private Long personId;

    /** 岗位ID */
    private Long postId;

    /** 组织ID */
    private Long orgId;

    /** 上级岗位ID */
    private Long superiorPostId;

    /** 上级人员ID */
    private Long superiorPersonId;

    /** 汇报关系类型：PRIMARY/DIAGONAL/FUNCTIONAL */
    private String relationType;

    /** 是否主岗 */
    private Integer isPrimary;

    /** 排序号 */
    private Integer sortOrder;

    /** 生效日期 */
    private LocalDate effectiveDate;

    /** 失效日期 */
    private LocalDate expiryDate;

    /** 是否当前版本 */
    private Integer isCurrent;
}