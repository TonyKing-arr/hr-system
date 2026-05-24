package com.hr.recruitment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("job_postings")
public class JobPosting extends BaseEntity {
    private String tenantId;
    private String postingNo;
    private Long requirementId;
    private String title;
    private String channel;
    private String channelUrl;
    private LocalDate publishDate;
    private LocalDate expireDate;
    private Integer viewCount;
    private Integer applyCount;
    private String status;
}