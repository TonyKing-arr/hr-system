package com.hr.workflow.service;

import com.hr.workflow.dto.*;
import java.util.Map;

public interface WorkflowEngine {
    String deployWorkflow(WorkflowDeployDTO dto);
    String startWorkflow(WorkflowStartDTO dto);
    void suspendWorkflow(String instanceNo, String reason);
    void resumeWorkflow(String instanceNo);
    void cancelWorkflow(String instanceNo, String reason);
    void terminateWorkflow(String instanceNo, String reason);
    WorkflowInstanceDTO getWorkflowInstance(String instanceNo);
    WorkflowProgressDTO getWorkflowProgress(String instanceNo);
}