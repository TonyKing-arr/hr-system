package com.hr.salary.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class ApprovalRequestDTO {
    @NotEmpty private List<Long> resultIds;
    private String approvalId;
    private String comment;
}