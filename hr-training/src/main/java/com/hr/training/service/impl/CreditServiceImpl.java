package com.hr.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.training.dto.*;
import com.hr.training.entity.CreditRecord;
import com.hr.training.mapper.CreditRecordMapper;
import com.hr.training.service.CreditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreditServiceImpl implements CreditService {

    private final CreditRecordMapper creditRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantCredit(Long personId, Double amount, String creditType, String remark) {
        CreditRecord record = new CreditRecord();
        record.setPersonId(personId);
        record.setCreditAmount(amount);
        record.setCreditType(creditType);
        record.setCreditDate(LocalDate.now());
        record.setCreditYear(LocalDate.now().getYear());
        record.setRemark(remark);
        creditRecordMapper.insert(record);
        log.info("授予学分: personId={}, amount={}, type={}", personId, amount, creditType);
    }

    @Override
    public Double getTotalCredit(Long personId) {
        return creditRecordMapper.selectList(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getPersonId, personId))
                .stream()
                .mapToDouble(CreditRecord::getCreditAmount)
                .sum();
    }

    @Override
    public Double getYearlyCredit(Long personId, Integer year) {
        return creditRecordMapper.selectList(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getPersonId, personId)
                        .eq(CreditRecord::getCreditYear, year))
                .stream()
                .mapToDouble(CreditRecord::getCreditAmount)
                .sum();
    }

    @Override
    public List<CreditRecordDTO> getCreditRecords(Long personId) {
        return creditRecordMapper.selectList(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getPersonId, personId)
                        .orderByDesc(CreditRecord::getCreditDate))
                .stream().map(r -> {
                    CreditRecordDTO dto = new CreditRecordDTO();
                    dto.setPersonId(r.getPersonId());
                    dto.setCreditAmount(r.getCreditAmount());
                    dto.setCreditType(r.getCreditType());
                    dto.setCreditDate(r.getCreditDate());
                    dto.setRemark(r.getRemark());
                    return dto;
                }).collect(Collectors.toList());
    }
}