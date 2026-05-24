package com.hr.training.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EnrollmentDTO {
    private String enrollmentId;
    private Long personId;
    private String personName;
    private String courseCode;
    private String courseName;
    private LocalDateTime enrollTime;
    private String enrollmentStatus;
    private String completionStatus;
    private Double score;
}