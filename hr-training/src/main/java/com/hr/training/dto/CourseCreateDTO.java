package com.hr.training.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CourseCreateDTO {
    private String courseCode;
    private String courseName;
    private String courseType;
    private String category;
    private String description;
    private String targetAudience;
    private Integer duration;
    private Double credit;
    private String instructor;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxParticipants;
}