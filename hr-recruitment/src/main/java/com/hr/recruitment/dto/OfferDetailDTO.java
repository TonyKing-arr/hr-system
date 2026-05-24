package com.hr.recruitment.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class OfferDetailDTO {
    private String offerNo;
    private String candidateName;
    private String position;
    private Long orgId;
    private String orgName;
    private String salary;
    private String probationSalary;
    private Integer probationMonths;
    private LocalDate expectedJoinDate;
    private LocalDate expireDate;
    private String approvalStatus;
    private String status;
}