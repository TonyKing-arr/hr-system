package com.hr.training.service;

import com.hr.training.dto.*;
import java.util.List;

public interface ReportService {
    List<ReportDefinitionDTO> listReportDefinitions();
    ReportDefinitionDTO getReportDefinition(String reportCode);
    String executeReport(ReportExecuteDTO dto);
    ReportResultDTO getReportResult(String executionId);
    List<ReportExecutionDTO> getReportExecutions(String reportCode);
    void scheduleReport(String reportCode, String cronExpression);
    void cancelScheduledReport(String reportCode);
}