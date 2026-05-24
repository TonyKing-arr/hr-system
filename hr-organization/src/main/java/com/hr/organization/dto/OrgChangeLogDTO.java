package com.hr.organization.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class OrgChangeLogDTO {
    private Long id;
    private String changeType;
    private String targetType;
    private Long targetId;
    private String changeReason;
    private LocalDate changeDate;
    private Long operatorId;
    private LocalDateTime operateTime;
}