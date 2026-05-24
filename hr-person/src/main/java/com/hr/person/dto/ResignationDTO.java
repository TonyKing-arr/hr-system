package com.hr.person.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ResignationDTO {
    @NotNull private Long personId;
    @NotNull private LocalDate resignDate;
    private String reason;
    private String resignType;
}