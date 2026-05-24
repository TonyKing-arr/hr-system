package com.hr.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.workflow.entity.ApprovalNode;
import com.hr.workflow.mapper.ApprovalNodeMapper;
import com.hr.workflow.service.DynamicApprovalChainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicApprovalChainServiceImpl implements DynamicApprovalChainService {

    private final ApprovalNodeMapper approvalNodeMapper;

    @Override
    public List<String> resolveApprovers(String processKey, String nodeKey, Map<String, Object> variables) {
        List<ApprovalNode> nodes = approvalNodeMapper.selectList(
                new LambdaQueryWrapper<ApprovalNode>()
                        .eq(ApprovalNode::getNodeKey, nodeKey)
                        .eq(ApprovalNode::getStatus, "ACTIVE"));

        if (nodes.isEmpty()) {
            log.warn("未找到审批节点: processKey={}, nodeKey={}", processKey, nodeKey);
            return List.of();
        }

        ApprovalNode node = nodes.get(0);

        // 按角色解析审批人
        if (node.getApproverRole() != null && !node.getApproverRole().isEmpty()) {
            List<String> approvers = new ArrayList<>();
            String role = node.getApproverRole();
            if ("MANAGER".equals(role) && variables.containsKey("departmentManager")) {
                approvers.add((String) variables.get("departmentManager"));
            } else if ("HR".equals(role) && variables.containsKey("hrAdmin")) {
                approvers.add((String) variables.get("hrAdmin"));
            } else if ("DIRECT_SUPERIOR".equals(role) && variables.containsKey("superiorId")) {
                approvers.add((String) variables.get("superiorId"));
            }
            return approvers;
        }

        // 按表达式解析
        String expr = node.getApproverExpression();
        if (expr != null && !expr.isEmpty()) {
            return resolveApproversByExpression(expr, variables);
        }

        return List.of();
    }

    @Override
    public List<String> resolveApproversByExpression(String expression, Map<String, Object> variables) {
        List<String> approvers = new ArrayList<>();
        try {
            // 简单占位符替换: ${approverId} 或 ${managerId}
            if (expression.contains("${") && expression.contains("}")) {
                String key = expression.substring(expression.indexOf("${") + 2, expression.indexOf("}"));
                Object value = variables.get(key);
                if (value != null) {
                    approvers.add(value.toString());
                }
            }
        } catch (Exception e) {
            log.error("解析审批人表达式失败: expression={}", expression, e);
        }
        return approvers;
    }

    @Override
    public String resolveNextNode(String processKey, String currentNode, Map<String, Object> variables) {
        List<ApprovalNode> nodes = approvalNodeMapper.selectList(
                new LambdaQueryWrapper<ApprovalNode>()
                        .orderByAsc(ApprovalNode::getSortOrder));

        int currentIndex = -1;
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getNodeKey().equals(currentNode)) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex >= 0 && currentIndex < nodes.size() - 1) {
            return nodes.get(currentIndex + 1).getNodeKey();
        }
        return null;
    }

    @Override
    public boolean shouldSkipNode(String nodeKey, Map<String, Object> variables) {
        List<ApprovalNode> nodes = approvalNodeMapper.selectList(
                new LambdaQueryWrapper<ApprovalNode>()
                        .eq(ApprovalNode::getNodeKey, nodeKey));
        if (nodes.isEmpty()) return false;

        ApprovalNode node = nodes.get(0);
        String skipExpr = node.getSkipExpression();
        if (skipExpr == null || skipExpr.isEmpty()) return false;

        // 简单条件：例如 "amount<5000" 表示金额小于5000时跳过
        if (skipExpr.contains("<") && variables.containsKey("amount")) {
            double amount = Double.parseDouble(variables.get("amount").toString());
            double threshold = Double.parseDouble(skipExpr.replaceAll("[^0-9.]", ""));
            return amount < threshold;
        }
        return false;
    }

    @Override
    public boolean shouldAutoPass(String nodeKey, Map<String, Object> variables) {
        List<ApprovalNode> nodes = approvalNodeMapper.selectList(
                new LambdaQueryWrapper<ApprovalNode>()
                        .eq(ApprovalNode::getNodeKey, nodeKey));
        if (nodes.isEmpty()) return false;

        String autoPassCondition = nodes.get(0).getAutoPassCondition();
        if (autoPassCondition == null || autoPassCondition.isEmpty()) return false;

        // 简单条件解析
        if ("approver_is_initiator".equals(autoPassCondition)) {
            return variables.get("approverId") != null
                    && variables.get("approverId").equals(variables.get("initiatorId"));
        }
        return false;
    }
}