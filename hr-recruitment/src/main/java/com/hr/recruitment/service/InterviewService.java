package com.hr.recruitment.service;

import com.hr.recruitment.dto.*;

import java.util.List;

public interface InterviewService {
    String scheduleInterview(InterviewScheduleDTO dto);
    void updateInterviewResult(InterviewResultDTO dto);
    List<InterviewDTO> getUpcomingInterviews(Long interviewerId);
    List<InterviewDTO> getCandidateInterviewHistory(Long resumeId);
    void cancelInterview(String interviewNo, String reason);
    void sendInterviewNotice(String interviewNo);
}