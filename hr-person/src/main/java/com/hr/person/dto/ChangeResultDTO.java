package com.hr.person.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ChangeResultDTO {
    private Long id;
    private Long personId;
    private String changeType;
    private Long toOrgId;
    private Long toPostId;
    private LocalDate effectiveDate;
    private String status;
    private LocalDateTime createTime;
}