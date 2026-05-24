package com.hr.workflow.service;

import com.hr.workflow.dto.*;
import java.util.List;

public interface ApprovalActionService {
    void approve(ApprovalActionDTO dto);
    void reject(ApprovalActionDTO dto);
    void returnToPrevious(ApprovalActionDTO dto);
    void transfer(TransferDTO dto);
    void addSign(AddSignDTO dto);
    void urge(UrgeDTO dto);
    List<ApprovalRecordDTO> getApprovalRecords(String instanceNo);
    List<ApprovalRecordDTO> getPendingApprovals(String approverId);
}