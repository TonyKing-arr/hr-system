package com.hr.attendance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class OvertimeQueryDTO {
    private Long personId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Integer pageNum;
    private Integer pageSize;
}