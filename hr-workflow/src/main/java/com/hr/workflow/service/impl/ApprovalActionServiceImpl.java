package com.hr.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.workflow.dto.*;
import com.hr.workflow.entity.ApprovalRecord;
import com.hr.workflow.entity.WorkflowInstance;
import com.hr.workflow.mapper.ApprovalRecordMapper;
import com.hr.workflow.mapper.WorkflowInstanceMapper;
import com.hr.workflow.service.ApprovalActionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalActionServiceImpl implements ApprovalActionService {

    private final ApprovalRecordMapper approvalRecordMapper;
    private final WorkflowInstanceMapper workflowInstanceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(ApprovalActionDTO dto) {
        WorkflowInstance instance = getInstance(dto.getInstanceNo());
        createApprovalRecord(dto, instance, "APPROVE");
        log.info("审批通过: instanceNo={}, nodeKey={}, approverId={}",
                dto.getInstanceNo(), dto.getNodeKey(), dto.getApproverId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(ApprovalActionDTO dto) {
        WorkflowInstance instance = getInstance(dto.getInstanceNo());
        createApprovalRecord(dto, instance, "REJECT");

        // 拒绝后终止流程
        instance.setStatus("REJECTED");
        instance.setEndTime(LocalDateTime.now());
        instance.setDurationMs(Duration.between(instance.getStartTime(), LocalDateTime.now()).toMillis());
        workflowInstanceMapper.updateById(instance);

        log.info("审批拒绝: instanceNo={}, nodeKey={}, approverId={}",
                dto.getInstanceNo(), dto.getNodeKey(), dto.getApproverId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnToPrevious(ApprovalActionDTO dto) {
        WorkflowInstance instance = getInstance(dto.getInstanceNo());
        createApprovalRecord(dto, instance, "RETURN");
        log.info("退回上一节点: instanceNo={}, nodeKey={}",
                dto.getInstanceNo(), dto.getNodeKey());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(TransferDTO dto) {
        WorkflowInstance instance = getInstance(dto.getInstanceNo());
        ApprovalRecord record = new ApprovalRecord();
        record.setInstanceId(instance.getId());
        record.setNodeKey(dto.getNodeKey());
        record.setApproverId(dto.getFromApproverId());
        record.setAction("TRANSFER");
        record.setComment(dto.getTransferReason());
        record.setActionSource("TRANSFER_TO_" + dto.getToApproverId());
        record.setApproveTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);
        log.info("审批转交: instanceNo={}, from={}, to={}",
                dto.getInstanceNo(), dto.getFromApproverId(), dto.getToApproverId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSign(AddSignDTO dto) {
        WorkflowInstance instance = getInstance(dto.getInstanceNo());
        ApprovalRecord record = new ApprovalRecord();
        record.setInstanceId(instance.getId());
        record.setNodeKey(dto.getNodeKey());
        record.setApproverId(dto.getAddSignUserId());
        record.setApproverName(dto.getAddSignUserName());
        record.setAction("ADD_SIGN");
        record.setAddSignType(dto.getAddSignType());
        record.setAddSignReason(dto.getAddSignReason());
        record.setActionSource("ADD_SIGN");
        record.setApproveTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);
        log.info("审批加签: instanceNo={}, addSignUser={}", dto.getInstanceNo(), dto.getAddSignUserId());
    }

    @Override
    public void urge(UrgeDTO dto) {
        log.info("催办: instanceNo={}, nodeKey={}, targetApproverId={}, message={}",
                dto.getInstanceNo(), dto.getNodeKey(), dto.getTargetApproverId(), dto.getUrgeMessage());
    }

    @Override
    public List<ApprovalRecordDTO> getApprovalRecords(String instanceNo) {
        WorkflowInstance instance = getInstance(instanceNo);
        List<ApprovalRecord> records = approvalRecordMapper.selectList(
                new LambdaQueryWrapper<ApprovalRecord>()
                        .eq(ApprovalRecord::getInstanceId, instance.getId())
                        .orderByAsc(ApprovalRecord::getCreateTime));

        return records.stream().map(r -> {
            ApprovalRecordDTO dto = new ApprovalRecordDTO();
            BeanUtils.copyProperties(r, dto);
            dto.setRecordId(r.getId());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ApprovalRecordDTO> getPendingApprovals(String approverId) {
        List<ApprovalRecord> records = approvalRecordMapper.selectList(
                new LambdaQueryWrapper<ApprovalRecord>()
                        .eq(ApprovalRecord::getApproverId, approverId)
                        .eq(ApprovalRecord::getAction, "PENDING"));
        return records.stream().map(r -> {
            ApprovalRecordDTO dto = new ApprovalRecordDTO();
            BeanUtils.copyProperties(r, dto);
            dto.setRecordId(r.getId());
            return dto;
        }).collect(Collectors.toList());
    }

    private void createApprovalRecord(ApprovalActionDTO dto, WorkflowInstance instance, String action) {
        ApprovalRecord record = new ApprovalRecord();
        record.setInstanceId(instance.getId());
        record.setNodeKey(dto.getNodeKey());
        record.setApproverId(dto.getApproverId());
        record.setApproverName(dto.getApproverName());
        record.setAction(action);
        record.setComment(dto.getComment());
        record.setApproveTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);
    }

    private WorkflowInstance getInstance(String instanceNo) {
        WorkflowInstance instance = workflowInstanceMapper.selectOne(
                new LambdaQueryWrapper<WorkflowInstance>()
                        .eq(WorkflowInstance::getInstanceNo, instanceNo));
        if (instance == null) throw new BusinessException("流程实例不存在: " + instanceNo);
        return instance;
    }
}