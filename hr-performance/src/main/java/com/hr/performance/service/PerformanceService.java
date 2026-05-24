package com.hr.performance.service;

import com.hr.performance.dto.*;
import java.util.List;

public interface PerformanceService {
    String createPlan(PerformancePlanCreateDTO dto);
    void publishPlan(String planNo);
    void closePlan(String planNo);
    List<PerformancePlanDTO> listPlans(PerformancePlanQueryDTO query);
    PerformancePlanDetailDTO getPlanDetail(String planNo);
    void assignKpi(String planNo, KpiAssignmentDTO dto);
    AssessmentResultDTO submitSelfAssessment(SelfAssessmentDTO dto);
    AssessmentResultDTO submitManagerAssessment(ManagerAssessmentDTO dto);
    AssessmentResultDTO getAssessmentResult(String planNo, Long personId);
    List<AssessmentResultDTO> getPlanResults(String planNo);
}