package com.hr.performance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.performance.dto.*;
import com.hr.performance.entity.AssessmentResult;
import com.hr.performance.mapper.AssessmentResultMapper;
import com.hr.performance.service.ResultApplicationService;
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
public class ResultApplicationServiceImpl implements ResultApplicationService {

    private final AssessmentResultMapper resultMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String applyResult(ResultApplicationDTO dto) {
        AssessmentResult result = resultMapper.selectById(dto.getResultId());
        if (result == null) throw new BusinessException("考核结果不存在");
        result.setStatus("APPLIED");
        result.setApprovalId(dto.getApprovalId());
        resultMapper.updateById(result);
        log.info("考核结果应用: resultId={}, personId={}", dto.getResultId(), result.getPersonId());
        return result.getApprovalId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveApplication(String applicationId, String approvalResult) {
        List<AssessmentResult> results = resultMapper.selectList(
                new LambdaQueryWrapper<AssessmentResult>().eq(AssessmentResult::getApprovalId, applicationId));
        for (AssessmentResult r : results) {
            r.setStatus("APPROVED".equals(approvalResult) ? "CONFIRMED" : "REJECTED");
            resultMapper.updateById(r);
        }
        log.info("结果应用审批: applicationId={}, result={}", applicationId, approvalResult);
    }

    @Override
    public List<ResultApplicationDTO> getApplicationsByPlan(Long planId) {
        return resultMapper.selectList(
                new LambdaQueryWrapper<AssessmentResult>().eq(AssessmentResult::getPlanId, planId)
                        .isNotNull(AssessmentResult::getApprovalId))
                .stream().map(r -> {
                    ResultApplicationDTO dto = new ResultApplicationDTO();
                    BeanUtils.copyProperties(r, dto);
                    return dto;
                }).collect(Collectors.toList());
    }

    @Override
    public List<ResultApplicationDTO> getApplicationsByPerson(Long personId) {
        return resultMapper.selectList(
                new LambdaQueryWrapper<AssessmentResult>().eq(AssessmentResult::getPersonId, personId)
                        .isNotNull(AssessmentResult::getApprovalId))
                .stream().map(r -> {
                    ResultApplicationDTO dto = new ResultApplicationDTO();
                    BeanUtils.copyProperties(r, dto);
                    return dto;
                }).collect(Collectors.toList());
    }
}