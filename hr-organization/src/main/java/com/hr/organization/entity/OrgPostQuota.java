package com.hr.organization.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("org_post_quotas")
public class OrgPostQuota extends BaseEntity {
    private String tenantId;
    private Long postId;
    private Long orgId;
    private Integer planQuota;
    private Integer actualCount;
    private Integer vacancyCount;
    private String status;
    private String remark;
}