package com.hr.performance.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class CalibrationCreateDTO {
    private String calibrationName;
    private Long planId;
    private String calibrationType;
    private List<Long> committeeMemberIds;
    private LocalDate meetingDate;
    private String meetingNotes;
}