package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("interviews")
public class Interview extends BaseEntity {
    private String tenantId;
    private String interviewNo;
    private Long resumeId;
    private String candidateName;
    private String interviewRound;
    private String interviewType;
    private LocalDateTime plannedTime;
    private LocalDateTime actualTime;
    private String location;
    private String interviewerIds;
    private String interviewerNames;
    private String interviewResult;
    private Integer score;
    private String comment;
    private String status;
}