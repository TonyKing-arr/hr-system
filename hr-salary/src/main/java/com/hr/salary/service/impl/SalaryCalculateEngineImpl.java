package com.hr.salary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.salary.dto.*;
import com.hr.salary.entity.*;
import com.hr.salary.mapper.*;
import com.hr.salary.service.SalaryCalculateEngine;
import com.hr.salary.service.TaxCalculator;
import com.hr.salary.service.SocialInsuranceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 薪资计算引擎实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalaryCalculateEngineImpl implements SalaryCalculateEngine {

    private final SalaryResultMapper salaryResultMapper;
    private final SalaryItemMapper salaryItemMapper;
    private final SalaryGroupMapper salaryGroupMapper;
    private final TaxCalculator taxCalculator;
    private final SocialInsuranceCalculator socialCalculator;

    @Override
    public SalaryPreviewDTO preview(SalaryCalcRequestDTO request) {
        log.info("薪资试算: period={}", request.getSalaryPeriod());
        SalaryPreviewDTO preview = new SalaryPreviewDTO();
        preview.setSalaryPeriod(request.getSalaryPeriod());
        preview.setTotalCount(request.getPersonIds().size());
        preview.setEstimatedTotalAmount(new BigDecimal("0"));
        return preview;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<SalaryResult> calculate(SalaryCalcRequestDTO request) {
        log.info("开始薪资计算: period={}, personCount={}",
                request.getSalaryPeriod(), request.getPersonIds().size());

        List<SalaryResult> results = new ArrayList<>();
        for (Long personId : request.getPersonIds()) {
            SalaryResult result = calculateOne(personId, request.getSalaryPeriod(),
                    request.getSalaryGroupId(), request.getPayDate());
            if (result != null) {
                salaryResultMapper.insert(result);
                results.add(result);
            }
        }

        log.info("薪资计算完成: period={}, successCount={}",
                request.getSalaryPeriod(), results.size());
        return results;
    }

    private SalaryResult calculateOne(Long personId, String period,
                                       Long salaryGroupId, LocalDate payDate) {
        // 获取薪资组配置
        SalaryGroup group = salaryGroupMapper.selectById(salaryGroupId);
        if (group == null) throw new BusinessException("薪资组不存在");

        // 获取薪资项目
        List<SalaryItem> items = salaryItemMapper.selectList(
                new LambdaQueryWrapper<SalaryItem>()
                        .eq(SalaryItem::getStatus, "ACTIVE"));

        BigDecimal baseSalary = BigDecimal.ZERO;
        BigDecimal positionSalary = BigDecimal.ZERO;
        BigDecimal performanceSalary = BigDecimal.ZERO;
        BigDecimal allowance = BigDecimal.ZERO;
        BigDecimal bonus = BigDecimal.ZERO;
        BigDecimal deduction = BigDecimal.ZERO;

        for (SalaryItem item : items) {
            // 从各数据源获取薪资项目值（简化实现）
            switch (item.getCategory()) {
                case "BASE" -> baseSalary = item.getDefaultValue();
                case "POSITION" -> positionSalary = item.getDefaultValue();
                case "PERFORMANCE" -> performanceSalary = item.getDefaultValue();
                case "ALLOWANCE" -> allowance = allowance.add(item.getDefaultValue());
                case "BONUS" -> bonus = bonus.add(item.getDefaultValue());
                case "DEDUCTION" -> deduction = deduction.add(item.getDefaultValue());
            }
        }

        // 应纳税所得额
        BigDecimal grossPay = baseSalary.add(positionSalary)
                .add(performanceSalary).add(allowance)
                .add(bonus).subtract(deduction);

        // 计算社保公积金
        BigDecimal socialInsurance = socialCalculator.calculate(personId, grossPay);
        BigDecimal housingFund = socialCalculator.calculateFund(personId, grossPay);

        // 计算个税（累计预扣法）
        BigDecimal taxableIncome = grossPay.subtract(socialInsurance)
                .subtract(housingFund).subtract(new BigDecimal("5000"));
        BigDecimal tax = BigDecimal.ZERO;
        if (taxableIncome.compareTo(BigDecimal.ZERO) > 0) {
            tax = taxCalculator.calculate(personId, taxableIncome, period);
        }

        // 实发工资
        BigDecimal netSalary = grossPay.subtract(socialInsurance)
                .subtract(housingFund).subtract(tax);

        SalaryResult result = new SalaryResult();
        result.setTenantId(group.getTenantId());
        result.setPersonId(personId);
        result.setSalaryGroupId(salaryGroupId);
        result.setSalaryPeriod(period);
        result.setPayDate(payDate);
        result.setStatus("CALCULATED");
        result.setBaseSalary(baseSalary);
        result.setPositionSalary(positionSalary);
        result.setPerformanceSalary(performanceSalary);
        result.setAllowance(allowance);
        result.setBonus(bonus);
        result.setDeduction(deduction);
        result.setTaxableIncome(taxableIncome);
        result.setTax(tax);
        result.setSocialInsurance(socialInsurance);
        result.setHousingFund(housingFund);
        result.setNetSalary(netSalary);

        return result;
    }

    @Override
    public List<SalaryResult> getPersonResults(Long personId, String period) {
        LambdaQueryWrapper<SalaryResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalaryResult::getPersonId, personId)
                .eq(period != null, SalaryResult::getSalaryPeriod, period)
                .orderByDesc(SalaryResult::getCreateTime);
        return salaryResultMapper.selectList(wrapper);
    }

    @Override
    public List<SalaryResult> getPeriodResults(String period) {
        return salaryResultMapper.selectList(
                new LambdaQueryWrapper<SalaryResult>()
                        .eq(SalaryResult::getSalaryPeriod, period));
    }

    @Override
    public void approveResults(ApprovalRequestDTO request) {
        for (Long resultId : request.getResultIds()) {
            SalaryResult result = salaryResultMapper.selectById(resultId);
            if (result != null) {
                result.setStatus("APPROVED");
                result.setApprovalId(request.getApprovalId());
                salaryResultMapper.updateById(result);
            }
        }
        log.info("薪资审批完成: resultIds={}, approvalId={}",
                request.getResultIds(), request.getApprovalId());
    }

    @Override
    public void processPayment(PaymentRequestDTO request) {
        for (Long resultId : request.getResultIds()) {
            SalaryResult result = salaryResultMapper.selectById(resultId);
            if (result != null) {
                result.setStatus("PAID");
                salaryResultMapper.updateById(result);
            }
        }
        log.info("薪资发放处理: resultIds={}", request.getResultIds());
    }

    @Override
    public Object getSalaryItems(String tenantId) {
        LambdaQueryWrapper<SalaryItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(tenantId != null, SalaryItem::getTenantId, tenantId)
                .eq(SalaryItem::getStatus, "ACTIVE")
                .orderByAsc(SalaryItem::getSortOrder);
        return salaryItemMapper.selectList(wrapper);
    }

    @Override
    public Object getSalaryGroups(String tenantId) {
        LambdaQueryWrapper<SalaryGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(tenantId != null, SalaryGroup::getTenantId, tenantId)
                .eq(SalaryGroup::getStatus, "ACTIVE");
        return salaryGroupMapper.selectList(wrapper);
    }

    @Override
    public Object getSocialRecords(Long personId) {
        List<SalaryResult> results = salaryResultMapper.selectList(
                new LambdaQueryWrapper<SalaryResult>()
                        .eq(SalaryResult::getPersonId, personId)
                        .orderByDesc(SalaryResult::getSalaryPeriod));

        return results.stream().map(r -> {
            SocialRecordDTO dto = new SocialRecordDTO();
            dto.setPersonId(r.getPersonId());
            dto.setSalaryPeriod(r.getSalaryPeriod());
            dto.setSocialInsurance(r.getSocialInsurance());
            dto.setHousingFund(r.getHousingFund());
            dto.setStatus(r.getStatus());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public Object getTaxRecords(Long personId, Integer year) {
        LambdaQueryWrapper<SalaryResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalaryResult::getPersonId, personId)
                .eq(SalaryResult::getStatus, "PAID")
                .orderByDesc(SalaryResult::getSalaryPeriod);

        if (year != null) {
            wrapper.likeRight(SalaryResult::getSalaryPeriod, String.valueOf(year));
        }

        List<SalaryResult> results = salaryResultMapper.selectList(wrapper);
        return results.stream().map(r -> {
            TaxRecordDTO dto = new TaxRecordDTO();
            dto.setPersonId(r.getPersonId());
            dto.setSalaryPeriod(r.getSalaryPeriod());
            dto.setTaxableIncome(r.getTaxableIncome());
            dto.setTax(r.getTax());
            dto.setPayDate(r.getPayDate());
            return dto;
        }).collect(Collectors.toList());
    }
}