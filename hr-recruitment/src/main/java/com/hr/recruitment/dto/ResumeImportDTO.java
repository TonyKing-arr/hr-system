package com.hr.recruitment.dto;

import lombok.Data;

@Data
public class ResumeImportDTO {
    private String name;
    private String phone;
    private String email;
    private String source;
    private String sourceUrl;
    private String originalFilePath;
    private String sourceType;
}