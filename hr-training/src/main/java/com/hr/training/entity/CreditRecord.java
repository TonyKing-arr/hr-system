package com.hr.training.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("credit_records")
public class CreditRecord extends BaseEntity {
    private String tenantId;
    private Long personId;
    private Long courseId;
    private String creditType;
    private Double creditAmount;
    private LocalDate creditDate;
    private Integer creditYear;
    private String remark;
}