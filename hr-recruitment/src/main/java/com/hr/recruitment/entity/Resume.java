package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resumes")
public class Resume extends BaseEntity {
    private String tenantId;
    private String resumeNo;
    private String name;
    private String gender;
    private Integer age;
    private String phone;
    private String email;
    private String education;
    private String school;
    private String major;
    private String workYears;
    private String currentCompany;
    private String currentPosition;
    private String expectedSalary;
    private String expectedCity;
    private String skills;
    private String tags;
    private String source;
    private String sourceUrl;
    private String originalFilePath;
    private String parsedContent;
    private String dedupHash;
    private String dedupStatus;
    private Long dedupMasterId;
    private String status;
}