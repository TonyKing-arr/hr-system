package com.hr.organization.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostQuotaUpdateDTO {
    @NotNull @Min(0) private Integer planQuota;
}