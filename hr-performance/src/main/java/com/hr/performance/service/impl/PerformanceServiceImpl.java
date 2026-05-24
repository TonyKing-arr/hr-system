package com.hr.performance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.common.dto.PageDTO;
import com.hr.common.exception.BusinessException;
import com.hr.performance.dto.*;
import com.hr.performance.entity.AssessmentResult;
import com.hr.performance.entity.KpiIndicator;
import com.hr.performance.entity.OkrObjective;
import com.hr.performance.entity.PerformancePlan;
import com.hr.performance.mapper.*;
import com.hr.performance.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PerformanceServiceImpl implements PerformanceService {

    private final PerformancePlanMapper planMapper;
    private final KpiIndicatorMapper kpiMapper;
    private final OkrObjectiveMapper okrMapper;
    private final AssessmentResultMapper resultMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createPlan(PerformancePlanDTO dto) {
        PerformancePlan plan = new PerformancePlan();
        BeanUtils.copyProperties(dto, plan);
        plan.setPlanNo("PP" + System.currentTimeMillis());
        plan.setStatus("DRAFT");
        planMapper.insert(plan);
        log.info("创建考核方案: planNo={}", plan.getPlanNo());
        return plan.getPlanNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishPlan(String planNo) {
        PerformancePlan plan = getPlanByNo(planNo);
        if (!"DRAFT".equals(plan.getStatus())) throw new BusinessException("仅草稿状态的方案可发布");
        plan.setStatus("PUBLISHED");
        plan.setPublishDate(LocalDate.now());
        planMapper.updateById(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closePlan(String planNo) {
        PerformancePlan plan = getPlanByNo(planNo);
        plan.setStatus("CLOSED");
        plan.setCloseDate(LocalDate.now());
        planMapper.updateById(plan);
    }

    @Override
    public PageDTO<PerformancePlanDTO> listPlans(PlanQueryDTO query) {
        LambdaQueryWrapper<PerformancePlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getTenantId() != null, PerformancePlan::getTenantId, query.getTenantId())
                .eq(query.getPlanYear() != null, PerformancePlan::getPlanYear, query.getPlanYear())
                .eq(query.getStatus() != null, PerformancePlan::getStatus, query.getStatus())
                .orderByDesc(PerformancePlan::getCreateTime);

        Page<PerformancePlan> page = new Page<>(query.getCurrent(), query.getSize());
        Page<PerformancePlan> result = planMapper.selectPage(page, wrapper);

        List<PerformancePlanDTO> dtos = result.getRecords().stream().map(p -> {
            PerformancePlanDTO dto = new PerformancePlanDTO();
            BeanUtils.copyProperties(p, dto);
            return dto;
        }).collect(Collectors.toList());
        return PageDTO.of(result.getCurrent(), result.getSize(), result.getTotal(), dtos);
    }

    @Override
    public PerformancePlanDTO getPlanDetail(String planNo) {
        PerformancePlan plan = getPlanByNo(planNo);
        PerformancePlanDTO dto = new PerformancePlanDTO();
        BeanUtils.copyProperties(plan, dto);

        // 加载 KPI 指标
        List<KpiIndicator> kpis = kpiMapper.selectList(
                new LambdaQueryWrapper<KpiIndicator>().eq(KpiIndicator::getPlanId, plan.getId()));
        dto.setKpiIndicators(kpis);

        // 加载 OKR 目标
        List<OkrObjective> okrs = okrMapper.selectList(
                new LambdaQueryWrapper<OkrObjective>().eq(OkrObjective::getPlanId, plan.getId()));
        dto.setOkrObjectives(okrs);

        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignKpi(String planNo, List<KpiAssignmentDTO> assignments) {
        PerformancePlan plan = getPlanByNo(planNo);
        for (KpiAssignmentDTO assign : assignments) {
            KpiIndicator kpi = new KpiIndicator();
            BeanUtils.copyProperties(assign, kpi);
            kpi.setPlanId(plan.getId());
            kpiMapper.insert(kpi);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitSelfAssessment(String planNo, SelfAssessmentDTO dto) {
        PerformancePlan plan = getPlanByNo(planNo);
        AssessmentResult result = getOrCreateResult(plan.getId(), dto.getPersonId());
        result.setSelfAssessment(dto.getContent());
        resultMapper.updateById(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitManagerAssessment(String planNo, ManagerAssessmentDTO dto) {
        PerformancePlan plan = getPlanByNo(planNo);
        AssessmentResult result = getOrCreateResult(plan.getId(), dto.getPersonId());
        result.setManagerAssessment(dto.getContent());
        result.setTotalScore(dto.getScore());
        result.setAssessorId(dto.getManagerId());
        resultMapper.updateById(result);
    }

    @Override
    public AssessmentResultDTO getAssessmentResult(String planNo, Long personId) {
        PerformancePlan plan = getPlanByNo(planNo);
        AssessmentResult result = resultMapper.selectOne(
                new LambdaQueryWrapper<AssessmentResult>()
                        .eq(AssessmentResult::getPlanId, plan.getId())
                        .eq(AssessmentResult::getPersonId, personId));
        if (result == null) return null;
        AssessmentResultDTO dto = new AssessmentResultDTO();
        BeanUtils.copyProperties(result, dto);
        return dto;
    }

    @Override
    public List<AssessmentResultDTO> getPlanResults(String planNo) {
        PerformancePlan plan = getPlanByNo(planNo);
        return resultMapper.selectList(
                new LambdaQueryWrapper<AssessmentResult>().eq(AssessmentResult::getPlanId, plan.getId()))
                .stream().map(r -> {
                    AssessmentResultDTO dto = new AssessmentResultDTO();
                    BeanUtils.copyProperties(r, dto);
                    return dto;
                }).collect(Collectors.toList());
    }

    private PerformancePlan getPlanByNo(String planNo) {
        PerformancePlan plan = planMapper.selectOne(
                new LambdaQueryWrapper<PerformancePlan>().eq(PerformancePlan::getPlanNo, planNo));
        if (plan == null) throw new BusinessException("考核方案不存在: " + planNo);
        return plan;
    }

    private AssessmentResult getOrCreateResult(Long planId, Long personId) {
        AssessmentResult result = resultMapper.selectOne(
                new LambdaQueryWrapper<AssessmentResult>()
                        .eq(AssessmentResult::getPlanId, planId)
                        .eq(AssessmentResult::getPersonId, personId));
        if (result == null) {
            result = new AssessmentResult();
            result.setPlanId(planId);
            result.setPersonId(personId);
            result.setStatus("IN_PROGRESS");
            resultMapper.insert(result);
        }
        return result;
    }
}