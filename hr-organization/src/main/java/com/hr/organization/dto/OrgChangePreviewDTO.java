package com.hr.organization.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrgChangePreviewDTO {
    private String changeType;
    private String targetType;
    private Long targetId;
    private List<String> affectedOrgs;
    private List<String> affectedPosts;
    private List<String> affectedPersons;
    private List<String> warnings;
    private String summary;
}