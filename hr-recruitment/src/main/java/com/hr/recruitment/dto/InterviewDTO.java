package com.hr.recruitment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InterviewDTO {
    private String interviewNo;
    private String candidateName;
    private String interviewRound;
    private String interviewType;
    private LocalDateTime plannedTime;
    private String location;
    private String interviewerNames;
    private String status;
}