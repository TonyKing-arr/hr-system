package com.hr.recruitment.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class OfferCreateDTO {
    private Long resumeId;
    private String candidateName;
    private String position;
    private Long orgId;
    private String salary;
    private String probationSalary;
    private Integer probationMonths;
    private LocalDate expectedJoinDate;
    private String offerTemplateId;
}