package com.hr.training.service;

import com.hr.training.dto.CreditRecordDTO;
import com.hr.training.dto.CreditSummaryDTO;
import java.util.List;

public interface CreditService {
    void grantCredit(CreditRecordDTO dto);
    void revokeCredit(Long creditId, String reason);
    List<CreditRecordDTO> getPersonCredits(Long personId, Integer year);
    CreditSummaryDTO getPersonCreditSummary(Long personId, Integer year);
    List<CreditSummaryDTO> getOrgCreditSummary(Long orgId, Integer year);
    boolean validateCreditRequirement(Long personId, String requirementType, Double requiredCredits);
}