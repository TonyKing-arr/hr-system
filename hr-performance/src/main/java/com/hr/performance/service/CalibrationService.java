package com.hr.performance.service;

import com.hr.performance.dto.*;
import java.util.List;

public interface CalibrationService {
    String createCalibration(CalibrationCreateDTO dto);
    void startCalibration(String calibrationNo);
    void submitCalibrationVote(CalibrationVoteDTO dto);
    CalibrationResultDTO getCalibrationResult(String calibrationNo);
    void approveCalibrationResult(String calibrationNo, String approvalResult);
}