package com.hr.performance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.performance.dto.*;
import com.hr.performance.entity.AssessmentResult;
import com.hr.performance.mapper.AssessmentResultMapper;
import com.hr.performance.service.ForceDistributionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ForceDistributionServiceImpl implements ForceDistributionService {

    private final AssessmentResultMapper resultMapper;

    private static final Map<String, Double> DEFAULT_DISTRIBUTION = Map.of(
            "S", 0.05, "A", 0.15, "B", 0.60, "C", 0.15, "D", 0.05);

    @Override
    public DistributionResultDTO calculateDistribution(Long planId) {
        List<AssessmentResult> results = resultMapper.selectList(
                new LambdaQueryWrapper<AssessmentResult>().eq(AssessmentResult::getPlanId, planId));

        int total = results.size();
        if (total == 0) return new DistributionResultDTO();

        List<AssessmentResult> sorted = results.stream()
                .sorted(Comparator.comparing(AssessmentResult::getTotalScore,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());

        DistributionResultDTO result = new DistributionResultDTO();
        result.setTotalPersons(total);
        result.setPlanId(planId);

        List<DistributionResultDTO.GradeDistribution> grades = new ArrayList<>();
        int cursor = 0;
        for (Map.Entry<String, Double> entry : DEFAULT_DISTRIBUTION.entrySet()) {
            String grade = entry.getKey();
            double ratio = entry.getValue();
            int count = (int) Math.round(total * ratio);
            if (cursor == sorted.size()) break;

            DistributionResultDTO.GradeDistribution gd = new DistributionResultDTO.GradeDistribution();
            gd.setGrade(grade);
            gd.setRatio(ratio);
            gd.setCount(count);

            List<Long> personIds = new ArrayList<>();
            for (int i = cursor; i < Math.min(cursor + count, sorted.size()); i++) {
                personIds.add(sorted.get(i).getPersonId());
                sorted.get(i).setGrade(grade);
            }
            gd.setPersonIds(personIds);
            grades.add(gd);
            cursor += count;
        }
        result.setDistributions(grades);

        log.info("强制分布计算: planId={}, total={}", planId, total);
        return result;
    }

    @Override
    public void applyDistribution(Long planId, DistributionResultDTO distribution) {
        for (DistributionResultDTO.GradeDistribution gd : distribution.getDistributions()) {
            for (Long personId : gd.getPersonIds()) {
                AssessmentResult ar = resultMapper.selectOne(
                        new LambdaQueryWrapper<AssessmentResult>()
                                .eq(AssessmentResult::getPlanId, planId)
                                .eq(AssessmentResult::getPersonId, personId));
                if (ar != null) {
                    ar.setGrade(gd.getGrade());
                    resultMapper.updateById(ar);
                }
            }
        }
        log.info("强制分布应用: planId={}", planId);
    }

    @Override
    public boolean validateDistribution(Long planId, DistributionResultDTO distribution) {
        List<AssessmentResult> results = resultMapper.selectList(
                new LambdaQueryWrapper<AssessmentResult>().eq(AssessmentResult::getPlanId, planId));
        int totalIds = distribution.getDistributions().stream()
                .mapToInt(g -> g.getPersonIds().size()).sum();
        return totalIds == results.size();
    }
}