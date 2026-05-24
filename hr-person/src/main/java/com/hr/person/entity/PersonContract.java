package com.hr.person.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("person_contracts")
public class PersonContract extends BaseEntity {
    private String tenantId;
    private Long personId;
    private String contractNo;
    private String contractType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer contractTerm;
    private String signCompany;
    private String status;
    private Boolean indefiniteTerm;
    private String remark;
}