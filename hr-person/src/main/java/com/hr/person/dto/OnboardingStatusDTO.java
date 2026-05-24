package com.hr.person.dto;

import lombok.Data;

@Data
public class OnboardingStatusDTO {
    private Long personId;
    private String status;
    private String currentStep;
    private String nextStep;
}