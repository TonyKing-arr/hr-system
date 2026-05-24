package com.hr.salary.dto;

import lombok.Data;

@Data
public class BatchResultDTO {
    private String batchNo;
    private int totalCount;
    private String status;
}