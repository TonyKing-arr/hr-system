package com.hr.salary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class SalaryCalcRequestDTO {
    @NotEmpty private List<Long> personIds;
    @NotBlank private String salaryPeriod;
    @NotNull private Long salaryGroupId;
    private LocalDate payDate;
}