package com.hr.person.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 人员基本信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("persons")
public class Person extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID */
    private String tenantId;

    /** 工号 */
    private String employeeNo;

    /** 姓名 */
    private String name;

    /** 曾用名 */
    private String formerName;

    /** 性别：M/F */
    private String gender;

    /** 出生日期 */
    private LocalDate birthDate;

    /** 身份证号 */
    private String idCardNo;

    /** 民族 */
    private String ethnicity;

    /** 籍贯 */
    private String nativePlace;

    /** 政治面貌 */
    private String politicalStatus;

    /** 婚姻状况 */
    private String maritalStatus;

    /** 手机号 */
    private String mobile;

    /** 邮箱 */
    private String email;

    /** 最高学历 */
    private String highestEducation;

    /** 毕业院校 */
    private String graduateSchool;

    /** 专业 */
    private String major;

    /** 入职日期 */
    private LocalDate entryDate;

    /** 转正日期 */
    private LocalDate regularDate;

    /** 离职日期 */
    private LocalDate resignDate;

    /** 人员状态：ONBOARDING/ACTIVE/SUSPENDED/RESIGNED */
    private String status;

    /** 所属组织ID */
    private Long orgId;

    /** 所属岗位ID */
    private Long postId;

    /** 直接上级ID */
    private Long superiorId;

    /** 员工类型：REGULAR/CONTRACT/INTERN/OUTSOURCE */
    private String employeeType;

    /** 合同类型 */
    private String contractType;

    /** 合同到期日 */
    private LocalDate contractEndDate;

    /** 试用期月数 */
    private Integer probationMonths;

    /** 紧急联系人 */
    private String emergencyContact;

    /** 紧急联系电话 */
    private String emergencyPhone;

    /** 备注 */
    private String remark;
}