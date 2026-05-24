package com.hr.workflow.dto;

import lombok.Data;
import java.util.List;

@Data
public class WorkflowProgressDTO {
    private String instanceNo;
    private String status;
    private List<ProgressNode> nodes;
    private Integer totalNodes;
    private Integer completedNodes;
    private Double completionPercentage;

    @Data
    public static class ProgressNode {
        private String nodeKey;
        private String nodeName;
        private String nodeType;
        private String status;
        private String approverId;
        private String approverName;
        private String action;
        private String comment;
        private String approveTime;
    }
}