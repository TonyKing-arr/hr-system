package com.hr.organization.dto;

import lombok.Data;

@Data
public class PostQuotaDTO {
    private Long postId;
    private Integer planQuota;
    private Integer actualCount;
    private Integer availableQuota;
}