package com.hr.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.training.dto.*;
import com.hr.training.entity.CreditRecord;
import com.hr.training.entity.DevelopmentPlan;
import com.hr.training.entity.TalentMatrix;
import com.hr.training.mapper.CreditRecordMapper;
import com.hr.training.mapper.DevelopmentPlanMapper;
import com.hr.training.mapper.TalentMatrixMapper;
import com.hr.training.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final CreditRecordMapper creditMapper;
    private final DevelopmentPlanMapper devPlanMapper;
    private final TalentMatrixMapper matrixMapper;

    @Override
    public TrainingSummaryDTO getTrainingSummary(String tenantId, Integer year) {
        TrainingSummaryDTO summary = new TrainingSummaryDTO();

        // 学分统计
        Double totalCredit = creditMapper.selectList(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getTenantId, tenantId)
                        .eq(CreditRecord::getCreditYear, year))
                .stream().mapToDouble(CreditRecord::getCreditAmount).sum();
        summary.setTotalCredit(totalCredit);

        // 发展计划完成率
        List<DevelopmentPlan> plans = devPlanMapper.selectList(
                new LambdaQueryWrapper<DevelopmentPlan>()
                        .eq(DevelopmentPlan::getTenantId, tenantId)
                        .eq(DevelopmentPlan::getPlanYear, year));
        long completed = plans.stream().filter(p -> "COMPLETED".equals(p.getStatus())).count();
        summary.setTotalPlans((long) plans.size());
        summary.setCompletedPlans(completed);
        summary.setCompletionRate(plans.isEmpty() ? 0 : (double) completed / plans.size());

        return summary;
    }

    @Override
    public TalentMatrixReportDTO getTalentMatrixReport(Integer year) {
        List<TalentMatrix> matrices = matrixMapper.selectList(
                new LambdaQueryWrapper<TalentMatrix>().eq(TalentMatrix::getMatrixYear, year));

        Map<String, Long> distribution = matrices.stream()
                .collect(Collectors.groupingBy(TalentMatrix::getMatrixPosition, Collectors.counting()));

        TalentMatrixReportDTO report = new TalentMatrixReportDTO();
        report.setYear(year);
        report.setTotalPersons((long) matrices.size());
        report.setDistribution(distribution);
        return report;
    }

    @Override
    public CreditReportDTO getCreditReport(Long personId, Integer year) {
        List<CreditRecord> records = creditMapper.selectList(
                new LambdaQueryWrapper<CreditRecord>()
                        .eq(CreditRecord::getPersonId, personId)
                        .eq(CreditRecord::getCreditYear, year));

        Map<String, Double> byType = records.stream()
                .collect(Collectors.groupingBy(CreditRecord::getCreditType,
                        Collectors.summingDouble(CreditRecord::getCreditAmount)));

        CreditReportDTO report = new CreditReportDTO();
        report.setPersonId(personId);
        report.setYear(year);
        report.setTotalCredit(records.stream().mapToDouble(CreditRecord::getCreditAmount).sum());
        report.setCreditByType(byType);
        return report;
    }
}