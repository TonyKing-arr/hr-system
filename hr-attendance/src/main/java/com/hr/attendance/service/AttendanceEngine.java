package com.hr.attendance.service;

import com.hr.attendance.dto.AttendanceCalcRequest;
import com.hr.attendance.dto.AttendanceCalcResult;
import java.util.List;

public interface AttendanceEngine {
    List<AttendanceCalcResult> calculateDaily(List<AttendanceCalcRequest> requests);
    void calculateMonthly(String tenantId, String yearMonth);
    void recalculate(String tenantId, Long personId, String dateFrom, String dateTo);
}