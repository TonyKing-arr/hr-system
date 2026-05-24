package com.hr.performance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.performance.dto.*;
import com.hr.performance.entity.CalibrationRecord;
import com.hr.performance.mapper.CalibrationRecordMapper;
import com.hr.performance.mapper.PerformancePlanMapper;
import com.hr.performance.service.CalibrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CalibrationServiceImpl implements CalibrationService {

    private final CalibrationRecordMapper calibrationMapper;
    private final PerformancePlanMapper planMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createCalibration(CalibrationCreateDTO dto) {
        CalibrationRecord record = new CalibrationRecord();
        BeanUtils.copyProperties(dto, record);
        record.setCalibrationNo("CB" + System.currentTimeMillis());
        record.setStatus("DRAFT");
        calibrationMapper.insert(record);
        log.info("创建校准: calibrationNo={}", record.getCalibrationNo());
        return record.getCalibrationNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startCalibration(String calibrationNo) {
        CalibrationRecord record = getByNo(calibrationNo);
        record.setStatus("IN_PROGRESS");
        calibrationMapper.updateById(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitCalibrationVote(String calibrationNo, CalibrationVoteDTO vote) {
        CalibrationRecord record = getByNo(calibrationNo);
        // 记录投票，更新分布
        record.setAfterDistribution(vote.getProposedDistribution());
        calibrationMapper.updateById(record);
    }

    @Override
    public CalibrationResultDTO getCalibrationResult(String calibrationNo) {
        CalibrationRecord record = getByNo(calibrationNo);
        CalibrationResultDTO dto = new CalibrationResultDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveCalibrationResult(String calibrationNo, String approvalResult) {
        CalibrationRecord record = getByNo(calibrationNo);
        record.setStatus("APPROVED".equals(approvalResult) ? "APPROVED" : "REJECTED");
        calibrationMapper.updateById(record);
    }

    private CalibrationRecord getByNo(String calibrationNo) {
        CalibrationRecord record = calibrationMapper.selectOne(
                new LambdaQueryWrapper<CalibrationRecord>()
                        .eq(CalibrationRecord::getCalibrationNo, calibrationNo));
        if (record == null) throw new BusinessException("校准记录不存在: " + calibrationNo);
        return record;
    }
}