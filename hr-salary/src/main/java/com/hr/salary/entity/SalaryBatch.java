package com.hr.salary.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 薪资批处理
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("salary_batches")
public class SalaryBatch extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String tenantId;
    private String batchNo;
    private String salaryPeriod;
    private LocalDate payDate;
    private Integer totalCount;
    private Integer successCount;
    private Integer failCount;
    private String status;
    private String operatorId;
    private LocalDate startTime;
    private LocalDate endTime;
    private String remark;
}