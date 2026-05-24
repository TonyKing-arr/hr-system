package com.hr.attendance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LeaveQueryDTO {
    private Long personId;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Integer pageNum;
    private Integer pageSize;
}