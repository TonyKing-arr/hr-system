package com.hr.attendance.service;

import com.hr.attendance.dto.OvertimeApplicationDTO;
import com.hr.attendance.dto.OvertimeQueryDTO;

import java.util.List;

public interface OvertimeService {
    String applyOvertime(OvertimeApplicationDTO dto);
    void approveOvertime(String overtimeNo, String approvalResult, String comment);
    List<OvertimeApplicationDTO> queryOvertimeHistory(OvertimeQueryDTO dto);
    Double calculateOvertimeHours(OvertimeApplicationDTO dto);
}