package com.hr.training.service;

import com.hr.training.dto.*;
import java.util.List;

public interface SuccessionService {
    String createSuccessionPlan(SuccessionPlanCreateDTO dto);
    void updateSuccessionPlan(String planNo, SuccessionPlanUpdateDTO dto);
    void approveSuccessionPlan(String planNo, String approvalResult);
    void addCandidate(String planNo, CandidateAddDTO dto);
    void removeCandidate(String planNo, Long candidateId);
    List<SuccessionPlanDTO> listSuccessionPlans(SuccessionPlanQueryDTO query);
    SuccessionPlanDetailDTO getSuccessionPlanDetail(String planNo);
    List<SuccessionCandidateDTO> getPlanCandidates(String planNo);
    void updateCandidateReadiness(String planNo, Long candidateId, String readinessLevel, String developmentPlan);
}