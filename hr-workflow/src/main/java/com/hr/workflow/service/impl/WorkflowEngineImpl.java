package com.hr.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.workflow.dto.*;
import com.hr.workflow.entity.ApprovalNode;
import com.hr.workflow.entity.ApprovalRecord;
import com.hr.workflow.entity.WorkflowDefinition;
import com.hr.workflow.entity.WorkflowInstance;
import com.hr.workflow.mapper.*;
import com.hr.workflow.service.WorkflowEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowEngineImpl implements WorkflowEngine {

    private final WorkflowDefinitionMapper definitionMapper;
    private final WorkflowInstanceMapper instanceMapper;
    private final ApprovalNodeMapper nodeMapper;
    private final ApprovalRecordMapper recordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deployWorkflow(WorkflowDeployDTO dto) {
        WorkflowDefinition def = new WorkflowDefinition();
        def.setTenantId(dto.getTenantId());
        def.setProcessKey(dto.getProcessKey());
        def.setProcessName(dto.getProcessName());
        def.setProcessCategory(dto.getProcessCategory());
        def.setProcessDescription(dto.getProcessDescription());
        def.setBpmnXml(dto.getBpmnXml());
        def.setFormConfig(dto.getFormConfig());
        def.setBusinessKeyPrefix(dto.getBusinessKeyPrefix());
        def.setProcessType(dto.getProcessType());
        def.setStatus("DEPLOYED");
        def.setDeployTime(LocalDateTime.now());

        // 版本管理
        WorkflowDefinition latest = definitionMapper.selectOne(
                new LambdaQueryWrapper<WorkflowDefinition>()
                        .eq(WorkflowDefinition::getProcessKey, dto.getProcessKey())
                        .eq(WorkflowDefinition::getIsLatest, 1));
        def.setVersion(latest != null ? latest.getVersion() + 1 : 1);
        def.setIsLatest(1);

        // 历史版本置为非最新
        if (latest != null) {
            latest.setIsLatest(0);
            definitionMapper.updateById(latest);
        }

        definitionMapper.insert(def);
        log.info("流程定义部署: processKey={}, version={}", dto.getProcessKey(), def.getVersion());
        return dto.getProcessKey();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String startWorkflow(WorkflowStartDTO dto) {
        WorkflowDefinition def = definitionMapper.selectOne(
                new LambdaQueryWrapper<WorkflowDefinition>()
                        .eq(WorkflowDefinition::getProcessKey, dto.getProcessKey())
                        .eq(WorkflowDefinition::getIsLatest, 1));
        if (def == null) throw new BusinessException("流程定义不存在");

        WorkflowInstance instance = new WorkflowInstance();
        instance.setTenantId(dto.getTenantId());
        instance.setDefinitionId(def.getId());
        instance.setProcessKey(dto.getProcessKey());
        instance.setInstanceNo("WF" + System.currentTimeMillis());
        instance.setBusinessKey(dto.getBusinessKey());
        instance.setBusinessType(dto.getBusinessType());
        instance.setTitle(dto.getTitle());
        instance.setInitiatorId(dto.getInitiatorId());
        instance.setInitiatorName(dto.getInitiatorName());
        instance.setStartTime(LocalDateTime.now());
        instance.setStatus("RUNNING");

        instanceMapper.insert(instance);
        log.info("流程实例启动: instanceNo={}, processKey={}", instance.getInstanceNo(), dto.getProcessKey());
        return instance.getInstanceNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void suspendWorkflow(String instanceNo, String reason) {
        WorkflowInstance instance = getInstanceByNo(instanceNo);
        if (!"RUNNING".equals(instance.getStatus())) {
            throw new BusinessException("仅运行中的流程可挂起");
        }
        instance.setStatus("SUSPENDED");
        instance.setSuspendReason(reason);
        instanceMapper.updateById(instance);
        log.info("流程挂起: instanceNo={}, reason={}", instanceNo, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resumeWorkflow(String instanceNo) {
        WorkflowInstance instance = getInstanceByNo(instanceNo);
        if (!"SUSPENDED".equals(instance.getStatus())) {
            throw new BusinessException("仅挂起状态的流程可恢复");
        }
        instance.setStatus("RUNNING");
        instanceMapper.updateById(instance);
        log.info("流程恢复: instanceNo={}", instanceNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelWorkflow(String instanceNo, String reason) {
        WorkflowInstance instance = getInstanceByNo(instanceNo);
        instance.setStatus("CANCELLED");
        instance.setCancelReason(reason);
        instance.setEndTime(LocalDateTime.now());
        instance.setDurationMs(
                java.time.Duration.between(instance.getStartTime(), LocalDateTime.now()).toMillis());
        instanceMapper.updateById(instance);
        log.info("流程取消: instanceNo={}, reason={}", instanceNo, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void terminateWorkflow(String instanceNo, String reason) {
        WorkflowInstance instance = getInstanceByNo(instanceNo);
        instance.setStatus("TERMINATED");
        instance.setEndTime(LocalDateTime.now());
        instance.setDurationMs(
                java.time.Duration.between(instance.getStartTime(), LocalDateTime.now()).toMillis());
        instanceMapper.updateById(instance);
        log.info("流程终止: instanceNo={}, reason={}", instanceNo, reason);
    }

    @Override
    public WorkflowInstanceDTO getWorkflowInstance(String instanceNo) {
        WorkflowInstance instance = getInstanceByNo(instanceNo);
        WorkflowInstanceDTO dto = new WorkflowInstanceDTO();
        BeanUtils.copyProperties(instance, dto);
        return dto;
    }

    @Override
    public WorkflowProgressDTO getWorkflowProgress(String instanceNo) {
        WorkflowInstance instance = getInstanceByNo(instanceNo);

        // 查审批节点
        List<ApprovalNode> nodes = nodeMapper.selectList(
                new LambdaQueryWrapper<ApprovalNode>()
                        .eq(ApprovalNode::getDefinitionId, instance.getDefinitionId())
                        .orderByAsc(ApprovalNode::getSortOrder));

        // 查审批记录
        List<ApprovalRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<ApprovalRecord>()
                        .eq(ApprovalRecord::getInstanceId, instance.getId())
                        .orderByDesc(ApprovalRecord::getCreateTime));

        WorkflowProgressDTO progress = new WorkflowProgressDTO();
        progress.setInstanceNo(instanceNo);
        progress.setStatus(instance.getStatus());
        progress.setTotalNodes(nodes.size());

        List<WorkflowProgressDTO.ProgressNode> progressNodes = new ArrayList<>();
        int completed = 0;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (ApprovalNode node : nodes) {
            WorkflowProgressDTO.ProgressNode pn = new WorkflowProgressDTO.ProgressNode();
            pn.setNodeKey(node.getNodeKey());
            pn.setNodeName(node.getNodeName());
            pn.setNodeType(node.getNodeType());

            // 查找节点审批记录
            ApprovalRecord rec = records.stream()
                    .filter(r -> node.getNodeKey().equals(r.getNodeKey()))
                    .findFirst().orElse(null);
            if (rec != null) {
                pn.setStatus("COMPLETED");
                pn.setApproverId(rec.getApproverId());
                pn.setApproverName(rec.getApproverName());
                pn.setAction(rec.getAction());
                pn.setComment(rec.getComment());
                pn.setApproveTime(rec.getApproveTime() != null ? rec.getApproveTime().format(fmt) : null);
                completed++;
            } else if (node.getNodeKey().equals(instance.getCurrentNode())) {
                pn.setStatus("PROCESSING");
            } else {
                pn.setStatus("PENDING");
            }
            progressNodes.add(pn);
        }

        progress.setNodes(progressNodes);
        progress.setCompletedNodes(completed);
        progress.setCompletionPercentage(nodes.isEmpty() ? 0.0 :
                Math.round(completed * 100.0 / nodes.size() * 100.0) / 100.0);

        return progress;
    }

    private WorkflowInstance getInstanceByNo(String instanceNo) {
        WorkflowInstance instance = instanceMapper.selectOne(
                new LambdaQueryWrapper<WorkflowInstance>()
                        .eq(WorkflowInstance::getInstanceNo, instanceNo));
        if (instance == null) throw new BusinessException("流程实例不存在: " + instanceNo);
        return instance;
    }
}