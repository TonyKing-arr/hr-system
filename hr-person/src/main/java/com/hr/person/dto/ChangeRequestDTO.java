package com.hr.person.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ChangeRequestDTO {
    @NotNull private Long personId;
    @NotBlank private String changeType;
    private Long fromOrgId;
    private Long toOrgId;
    private Long fromPostId;
    private Long toPostId;
    private String fromGrade;
    private String toGrade;
    @NotNull private LocalDate effectiveDate;
    private String reason;
}