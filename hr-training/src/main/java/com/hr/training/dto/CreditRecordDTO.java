package com.hr.training.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CreditRecordDTO {
    private Long personId;
    private String personName;
    private Long courseId;
    private String courseName;
    private String creditType;
    private Double creditAmount;
    private LocalDate creditDate;
    private Integer creditYear;
    private String remark;
}