package com.hr.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.training.dto.*;
import com.hr.training.entity.DevelopmentPlan;
import com.hr.training.entity.SuccessionPlan;
import com.hr.training.mapper.DevelopmentPlanMapper;
import com.hr.training.mapper.SuccessionPlanMapper;
import com.hr.training.service.SuccessionService;
import com.hr.training.service.TalentReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SuccessionServiceImpl implements SuccessionService {

    private final SuccessionPlanMapper successionMapper;
    private final DevelopmentPlanMapper devPlanMapper;

    @Override
    public List<SuccessionPlan> getActiveSuccessionPlans(String tenantId) {
        return successionMapper.selectList(
                new LambdaQueryWrapper<SuccessionPlan>()
                        .eq(SuccessionPlan::getTenantId, tenantId)
                        .in(SuccessionPlan::getStatus, "APPROVED", "IN_PROGRESS"));
    }

    @Override
    public SuccessionPlan getPlanByNo(String planNo) {
        return successionMapper.selectOne(
                new LambdaQueryWrapper<SuccessionPlan>().eq(SuccessionPlan::getPlanNo, planNo));
    }

    @Override
    public List<DevelopmentPlan> getUnderDevelopmentPlans(String tenantId) {
        return devPlanMapper.selectList(
                new LambdaQueryWrapper<DevelopmentPlan>()
                        .eq(DevelopmentPlan::getTenantId, tenantId)
                        .ne(DevelopmentPlan::getStatus, "COMPLETED"));
    }
}