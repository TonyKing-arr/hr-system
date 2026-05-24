package com.hr.training.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CourseDTO {
    private String courseCode;
    private String courseName;
    private String courseType;
    private String category;
    private Integer duration;
    private Double credit;
    private String instructor;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer enrolledCount;
    private Integer maxParticipants;
    private String status;
}