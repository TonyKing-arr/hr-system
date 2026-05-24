package com.hr.attendance.service;

import com.hr.attendance.dto.LeaveApplicationDTO;
import com.hr.attendance.dto.LeaveBalanceDTO;
import com.hr.attendance.dto.LeaveQueryDTO;

import java.util.List;

public interface LeaveService {
    String applyLeave(LeaveApplicationDTO dto);
    void approveLeave(String leaveNo, String approvalResult, String comment);
    List<LeaveBalanceDTO> queryLeaveBalance(Long personId, String year);
    List<LeaveApplicationDTO> queryLeaveHistory(LeaveQueryDTO dto);
    boolean validateLeaveDays(LeaveApplicationDTO dto);
}