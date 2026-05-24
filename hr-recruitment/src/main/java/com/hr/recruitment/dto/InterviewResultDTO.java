package com.hr.recruitment.dto;

import lombok.Data;

@Data
public class InterviewResultDTO {
    private String interviewNo;
    private String interviewResult;
    private Integer score;
    private String comment;
    private String nextRoundSuggestion;
    private String nextInterviewerIds;
}