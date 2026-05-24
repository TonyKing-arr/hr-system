package com.hr.training.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CourseDetailDTO {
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
    private Integer enrolledCount;
    private Integer maxParticipants;
    private String status;
    private List<EnrollmentDTO> enrollments;
}