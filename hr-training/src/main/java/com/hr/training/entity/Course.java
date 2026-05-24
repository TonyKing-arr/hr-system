package com.hr.training.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("courses")
public class Course extends BaseEntity {
    private String tenantId;
    private String courseCode;
    private String courseName;
    private String courseType;
    private String category;
    private String description;
    private String targetAudience;
    private Integer duration;
    private Double credit;
    private String instructor;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxParticipants;
    private Integer enrolledCount;
    private String status;
}