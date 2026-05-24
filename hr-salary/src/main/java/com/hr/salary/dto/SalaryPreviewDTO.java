package com.hr.salary.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SalaryPreviewDTO {
    private String salaryPeriod;
    private int totalCount;
    private BigDecimal estimatedTotalAmount;
}