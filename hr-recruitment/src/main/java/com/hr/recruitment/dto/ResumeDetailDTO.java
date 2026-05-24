package com.hr.recruitment.dto;

import lombok.Data;
import java.util.List;

@Data
public class ResumeDetailDTO {
    private String resumeNo;
    private String name;
    private String gender;
    private Integer age;
    private String phone;
    private String email;
    private String education;
    private String school;
    private String major;
    private String workYears;
    private String currentCompany;
    private String currentPosition;
    private String expectedSalary;
    private String expectedCity;
    private String skills;
    private List<String> tags;
    private String source;
    private String parsedContent;
    private String dedupStatus;
    private String status;
}