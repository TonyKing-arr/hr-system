package com.hr.training.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("talent_matrix")
public class TalentMatrix extends BaseEntity {
    private String tenantId;
    private Long personId;
    private Integer matrixYear;
    private String performanceLevel;
    private String potentialLevel;
    private String matrixPosition;
    private LocalDate reviewDate;
    private Long reviewerId;
    private String reviewNotes;
    private String status;
}