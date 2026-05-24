package com.hr.salary.dto;

import lombok.Data;

@Data
public class BatchProgressDTO {
    private String batchNo;
    private int totalCount;
    private int successCount;
    private int failCount;
    private String status;
}