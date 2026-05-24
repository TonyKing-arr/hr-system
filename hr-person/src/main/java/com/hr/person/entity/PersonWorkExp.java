package com.hr.person.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 工作经历
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("person_work_exps")
public class PersonWorkExp extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long personId;
    private String companyName;
    private String position;
    private String department;
    private LocalDate startDate;
    private LocalDate endDate;
    private String referenceName;
    private String referencePhone;
    private String resignReason;
    private String description;
}