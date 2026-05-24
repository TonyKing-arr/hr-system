package com.hr.recruitment.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InterviewScheduleDTO {
    private Long resumeId;
    private String interviewRound;
    private String interviewType;
    private LocalDateTime plannedTime;
    private String location;
    private List<Long> interviewerIds;
    private String remark;
}