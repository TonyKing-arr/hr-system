package com.hr.salary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class BatchRequestDTO {
    @NotEmpty private List<Long> personIds;
    @NotBlank private String salaryPeriod;
    @NotNull private Long salaryGroupId;
    private LocalDate payDate;
}