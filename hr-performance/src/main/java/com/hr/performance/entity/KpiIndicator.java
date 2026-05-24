package com.hr.performance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kpi_indicators")
public class KpiIndicator extends BaseEntity {
    private String tenantId;
    private Long planId;
    private String indicatorCode;
    private String indicatorName;
    private String indicatorType;
    private String unit;
    private Double targetValue;
    private Double minValue;
    private Double maxValue;
    private Double weight;
    private String dataSource;
    private String formula;
    private String description;
    private String status;
}