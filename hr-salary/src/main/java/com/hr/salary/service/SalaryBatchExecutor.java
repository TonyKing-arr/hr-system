package com.hr.salary.service;

import com.hr.common.exception.BusinessException;
import com.hr.salary.dto.BatchProgressDTO;
import com.hr.salary.dto.BatchRequestDTO;
import com.hr.salary.dto.BatchResultDTO;
import com.hr.salary.entity.SalaryBatch;
import com.hr.salary.mapper.SalaryBatchMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 薪资分片批处理执行器
 * 按租户+薪资组分片，每片500人
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalaryBatchExecutor {

    private static final int SHARD_SIZE = 500;
    private final SalaryBatchMapper salaryBatchMapper;
    private final SalaryCalculateEngine calculateEngine;

    public BatchResultDTO startBatch(BatchRequestDTO request) {
        SalaryBatch batch = new SalaryBatch();
        batch.setBatchNo("BATCH-" + System.currentTimeMillis());
        batch.setSalaryPeriod(request.getSalaryPeriod());
        batch.setPayDate(request.getPayDate());
        batch.setTotalCount(request.getPersonIds().size());
        batch.setStatus("PENDING");
        salaryBatchMapper.insert(batch);

        log.info("启动薪资批处理: batchNo={}, totalCount={}", batch.getBatchNo(), batch.getTotalCount());

        BatchResultDTO result = new BatchResultDTO();
        result.setBatchNo(batch.getBatchNo());
        result.setTotalCount(batch.getTotalCount());
        result.setStatus("PENDING");
        return result;
    }

    public BatchProgressDTO getProgress(String batchId) {
        SalaryBatch batch = salaryBatchMapper.selectById(batchId);
        if (batch == null) throw new BusinessException("批次不存在");

        BatchProgressDTO progress = new BatchProgressDTO();
        progress.setBatchNo(batch.getBatchNo());
        progress.setTotalCount(batch.getTotalCount());
        progress.setSuccessCount(batch.getSuccessCount());
        progress.setFailCount(batch.getFailCount());
        progress.setStatus(batch.getStatus());
        return progress;
    }
}