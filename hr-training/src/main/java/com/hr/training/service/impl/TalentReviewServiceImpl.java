package com.hr.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.training.dto.*;
import com.hr.training.entity.DevelopmentPlan;
import com.hr.training.entity.SuccessionPlan;
import com.hr.training.entity.TalentMatrix;
import com.hr.training.mapper.DevelopmentPlanMapper;
import com.hr.training.mapper.SuccessionPlanMapper;
import com.hr.training.mapper.TalentMatrixMapper;
import com.hr.training.service.TalentReviewService;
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
public class TalentReviewServiceImpl implements TalentReviewService {

    private final DevelopmentPlanMapper devPlanMapper;
    private final SuccessionPlanMapper successionMapper;
    private final TalentMatrixMapper matrixMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createDevelopmentPlan(DevelopmentPlanDTO dto) {
        DevelopmentPlan plan = new DevelopmentPlan();
        BeanUtils.copyProperties(dto, plan);
        plan.setStatus("DRAFT");
        plan.setProgress(0.0);
        devPlanMapper.insert(plan);
        log.info("创建发展计划: personId={}, planYear={}", dto.getPersonId(), dto.getPlanYear());
        return String.valueOf(plan.getId());
    }

    @Override
    public List<DevelopmentPlanDTO> getPersonDevelopmentPlans(Long personId) {
        return devPlanMapper.selectList(
                new LambdaQueryWrapper<DevelopmentPlan>().eq(DevelopmentPlan::getPersonId, personId))
                .stream().map(p -> {
                    DevelopmentPlanDTO dto = new DevelopmentPlanDTO();
                    BeanUtils.copyProperties(p, dto);
                    return dto;
                }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDevelopmentProgress(Long planId, Double progress) {
        DevelopmentPlan plan = devPlanMapper.selectById(planId);
        if (plan == null) throw new BusinessException("发展计划不存在");
        plan.setProgress(progress);
        if (progress >= 100.0) {
            plan.setStatus("COMPLETED");
        }
        devPlanMapper.updateById(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createSuccessionPlan(SuccessionPlanDTO dto) {
        SuccessionPlan plan = new SuccessionPlan();
        BeanUtils.copyProperties(dto, plan);
        plan.setPlanNo("SP" + System.currentTimeMillis());
        plan.setStatus("DRAFT");
        successionMapper.insert(plan);
        log.info("创建继任者计划: planNo={}", plan.getPlanNo());
    }

    @Override
    public List<SuccessionPlanDTO> getSuccessionPlans(Long orgId) {
        return successionMapper.selectList(
                new LambdaQueryWrapper<SuccessionPlan>().eq(SuccessionPlan::getOrgId, orgId))
                .stream().map(p -> {
                    SuccessionPlanDTO dto = new SuccessionPlanDTO();
                    BeanUtils.copyProperties(p, dto);
                    return dto;
                }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTalentMatrix(TalentMatrixDTO dto) {
        TalentMatrix matrix = matrixMapper.selectOne(
                new LambdaQueryWrapper<TalentMatrix>()
                        .eq(TalentMatrix::getPersonId, dto.getPersonId())
                        .eq(TalentMatrix::getMatrixYear, dto.getMatrixYear()));
        if (matrix == null) {
            matrix = new TalentMatrix();
            BeanUtils.copyProperties(dto, matrix);
            matrixMapper.insert(matrix);
        } else {
            matrix.setPerformanceLevel(dto.getPerformanceLevel());
            matrix.setPotentialLevel(dto.getPotentialLevel());
            matrix.setMatrixPosition(dto.getMatrixPosition());
            matrixMapper.updateById(matrix);
        }
    }

    @Override
    public List<TalentMatrixDTO> getTalentMatrix(Integer matrixYear) {
        return matrixMapper.selectList(
                new LambdaQueryWrapper<TalentMatrix>().eq(TalentMatrix::getMatrixYear, matrixYear))
                .stream().map(m -> {
                    TalentMatrixDTO dto = new TalentMatrixDTO();
                    BeanUtils.copyProperties(m, dto);
                    return dto;
                }).collect(Collectors.toList());
    }
}