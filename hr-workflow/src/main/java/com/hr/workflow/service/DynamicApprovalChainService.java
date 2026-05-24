package com.hr.workflow.service;

import java.util.List;
import java.util.Map;

public interface DynamicApprovalChainService {
    List<String> resolveApprovers(String processKey, String nodeKey, Map<String, Object> variables);
    List<String> resolveApproversByExpression(String expression, Map<String, Object> variables);
    String resolveNextNode(String processKey, String currentNode, Map<String, Object> variables);
    boolean shouldSkipNode(String nodeKey, Map<String, Object> variables);
    boolean shouldAutoPass(String nodeKey, Map<String, Object> variables);
}