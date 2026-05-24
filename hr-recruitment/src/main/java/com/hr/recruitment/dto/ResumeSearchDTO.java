package com.hr.recruitment.dto;

import lombok.Data;

@Data
public class ResumeSearchDTO {
    private String resumeNo;
    private String name;
    private String education;
    private String workYears;
    private String currentPosition;
    private String source;
    private String status;
    private String importDate;
}