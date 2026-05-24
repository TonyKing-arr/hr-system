package com.hr.person.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 人员异动记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("person_changes")
public class PersonChange extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String tenantId;
    private Long personId;
    private String changeType;
    private Long fromOrgId;
    private Long toOrgId;
    private Long fromPostId;
    private Long toPostId;
    private String fromGrade;
    private String toGrade;
    private LocalDate effectiveDate;
    private String reason;
    private String approvalId;
    private String status;
    private Long operatorId;
}