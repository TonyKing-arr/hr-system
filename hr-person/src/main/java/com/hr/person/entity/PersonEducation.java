package com.hr.person.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 教育经历
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("person_educations")
public class PersonEducation extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long personId;
    private String schoolName;
    private String major;
    private String degree;
    private String educationType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer isHighest;
    private String certificateNo;
}