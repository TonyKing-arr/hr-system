package com.hr.person.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OnboardingStepDTO {
    @NotBlank private String step;
    private String result;
    private String remark;
}