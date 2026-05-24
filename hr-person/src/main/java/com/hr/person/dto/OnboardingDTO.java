package com.hr.person.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Data
public class OnboardingDTO {
    private String tenantId;
    @NotBlank private String employeeNo;
    @NotBlank private String name;
    private String gender;
    private String mobile;
    private String email;
    private Long orgId;
    private Long postId;
    private Long superiorId;
    private String employeeType;
    private LocalDate entryDate;
    private Integer probationMonths;
}