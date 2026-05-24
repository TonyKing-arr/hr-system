package com.hr.recruitment.dto;

import lombok.Data;
import java.util.List;

@Data
public class ResumeSearchRequest {
    private String keyword;
    private String education;
    private String workYears;
    private List<String> skills;
    private String source;
    private String status;
    private Integer pageNum;
    private Integer pageSize;
}