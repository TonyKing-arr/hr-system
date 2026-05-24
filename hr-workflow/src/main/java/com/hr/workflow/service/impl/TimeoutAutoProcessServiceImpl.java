package com.hr.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.workflow.entity.ApprovalNode;
import com.hr.workflow.entity.WorkflowInstance;
import com.hr.workflow.mapper.ApprovalNodeMapper;
import com.hr.workflow.mapper.WorkflowInstanceMapper;
import com.hr.workflow.service.TimeoutAutoProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimeoutAutoProcessServiceImpl implements TimeoutAutoProcessService {

    private final WorkflowInstanceMapper workflowInstanceMapper;
    private final ApprovalNodeMapper approvalNodeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndProcessTimeouts() {
        List<WorkflowInstance> runningInstances = workflowInstanceMapper.selectList(
                new LambdaQueryWrapper<WorkflowInstance>()
                        .eq(WorkflowInstance::getStatus, "RUNNING"));

        for (WorkflowInstance instance : runningInstances) {
            if (instance.getCurrentNode() == null) continue;

            List<ApprovalNode> nodes = approvalNodeMapper.selectList(
                    new LambdaQueryWrapper<ApprovalNode>()
                            .eq(ApprovalNode::getDefinitionId, instance.getDefinitionId())
                            .eq(ApprovalNode::getNodeKey, instance.getCurrentNode()));

            for (ApprovalNode node : nodes) {
                if (node.getTimeoutHours() != null && node.getTimeoutHours() > 0) {
                    long hoursSinceStart = ChronoUnit.HOURS.between(instance.getStartTime(), LocalDateTime.now());
                    if (hoursSinceStart > node.getTimeoutHours()) {
                        processTimeoutNode(instance.getInstanceNo(), node.getNodeKey());
                    }
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processTimeoutNode(String instanceNo, String nodeKey) {
        WorkflowInstance instance = workflowInstanceMapper.selectOne(
                new LambdaQueryWrapper<WorkflowInstance>()
                        .eq(WorkflowInstance::getInstanceNo, instanceNo));
        if (instance == null) return;

        List<ApprovalNode> nodes = approvalNodeMapper.selectList(
                new LambdaQueryWrapper<ApprovalNode>()
                        .eq(ApprovalNode::getDefinitionId, instance.getDefinitionId())
                        .eq(ApprovalNode::getNodeKey, nodeKey));

        for (ApprovalNode node : nodes) {
            if ("AUTO_APPROVE".equals(node.getTimeoutAction())) {
                autoProcessTimeout(instanceNo, nodeKey, "APPROVE");
            } else if ("AUTO_REJECT".equals(node.getTimeoutAction())) {
                autoProcessTimeout(instanceNo, nodeKey, "REJECT");
            } else if ("ESCALATE".equals(node.getTimeoutAction())) {
                escalateTimeout(instanceNo, nodeKey, node.getApproverRole());
            }
        }
    }

    @Override
    public void remindTimeoutApprovers(String instanceNo, String nodeKey) {
        log.info("超时提醒: instanceNo={}, nodeKey={}", instanceNo, nodeKey);
    }

    @Override
    public void autoProcessTimeout(String instanceNo, String nodeKey, String action) {
        log.info("超时自动处理: instanceNo={}, nodeKey={}, action={}", instanceNo, nodeKey, action);
    }

    @Override
    public void escalateTimeout(String instanceNo, String nodeKey, String escalationTarget) {
        log.info("超时升级: instanceNo={}, nodeKey={}, escalationTarget={}", instanceNo, nodeKey, escalationTarget);
    }
}