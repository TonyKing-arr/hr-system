package com.hr.performance.dto;

import lombok.Data;
import java.util.Map;

@Data
public class ForceDistributionResult {
    private String planNo;
    private String distributionRule;
    private Map<String, Integer> distribution;
    private List<DistributionItem> items;
    private String validationResult;

    @Data
    public static class DistributionItem {
        private Long personId;
        private String personName;
        private Double originalScore;
        private String originalGrade;
        private String adjustedGrade;
        private String adjustmentReason;
    }
}