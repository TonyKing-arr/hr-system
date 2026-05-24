package com.hr.performance.service;

import com.hr.performance.dto.ResultApplicationDTO;
import java.util.List;

public interface ResultApplicationService {
    String applyResult(ResultApplicationDTO dto);
    void approveApplication(String applicationId, String approvalResult, String comment);
    List<ResultApplicationDTO> getApplicationsByPlan(String planNo);
    List<ResultApplicationDTO> getApplicationsByPerson(Long personId, String year);
}