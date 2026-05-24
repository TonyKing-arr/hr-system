package com.hr.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class OrgChangeRequestDTO {
    @NotBlank private String changeType;
    @NotBlank private String targetType;
    @NotNull private Long targetId;
    private String changeReason;
    private LocalDate changeDate;
    private Long operatorId;
    private String afterSnapshot;
}