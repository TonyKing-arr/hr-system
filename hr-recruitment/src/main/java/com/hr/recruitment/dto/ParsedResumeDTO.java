package com.hr.recruitment.dto;

import lombok.Data;
import java.util.List;

@Data
public class ParsedResumeDTO {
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
    private List<String> skills;
    private List<String> workExperience;
    private List<String> educationList;
    private String rawText;
}