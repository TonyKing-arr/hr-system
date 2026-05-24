package com.hr.performance.dto;

import lombok.Data;
import java.util.List;

@Data
public class KpiAssignmentDTO {
    private Long personId;
    private List<KpiItem> kpiItems;

    @Data
    public static class KpiItem {
        private String indicatorCode;
        private Double targetValue;
        private Double weight;
    }
}