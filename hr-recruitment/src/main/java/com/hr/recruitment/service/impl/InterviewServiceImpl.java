package com.hr.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.recruitment.dto.*;
import com.hr.recruitment.entity.Interview;
import com.hr.recruitment.mapper.InterviewMapper;
import com.hr.recruitment.service.InterviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewMapper interviewMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String scheduleInterview(InterviewScheduleDTO dto) {
        Interview interview = new Interview();
        BeanUtils.copyProperties(dto, interview);
        interview.setInterviewNo("IV" + System.currentTimeMillis());
        interview.setStatus("SCHEDULED");
        interviewMapper.insert(interview);
        log.info("面试安排: interviewNo={}, candidate={}", interview.getInterviewNo(), dto.getCandidateName());
        return interview.getInterviewNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInterviewResult(String interviewNo, InterviewResultDTO dto) {
        Interview interview = getByNo(interviewNo);
        interview.setInterviewResult(dto.getResult());
        interview.setScore(dto.getScore());
        interview.setComment(dto.getComment());
        interview.setActualTime(LocalDateTime.now());
        interview.setStatus("COMPLETED");
        interviewMapper.updateById(interview);
    }

    @Override
    public List<InterviewDTO> getUpcomingInterviews(String interviewerId) {
        return interviewMapper.selectList(
                new LambdaQueryWrapper<Interview>()
                        .like(Interview::getInterviewerIds, interviewerId)
                        .eq(Interview::getStatus, "SCHEDULED")
                        .orderByAsc(Interview::getPlannedTime))
                .stream().map(i -> {
                    InterviewDTO dto = new InterviewDTO();
                    BeanUtils.copyProperties(i, dto);
                    return dto;
                }).collect(Collectors.toList());
    }

    @Override
    public List<InterviewDTO> getCandidateInterviewHistory(Long resumeId) {
        return interviewMapper.selectList(
                new LambdaQueryWrapper<Interview>()
                        .eq(Interview::getResumeId, resumeId)
                        .orderByDesc(Interview::getCreateTime))
                .stream().map(i -> {
                    InterviewDTO dto = new InterviewDTO();
                    BeanUtils.copyProperties(i, dto);
                    return dto;
                }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInterview(String interviewNo, String reason) {
        Interview interview = getByNo(interviewNo);
        interview.setStatus("CANCELLED");
        interview.setComment(reason);
        interviewMapper.updateById(interview);
    }

    @Override
    public void sendInterviewNotice(String interviewNo) {
        Interview interview = getByNo(interviewNo);
        log.info("发送面试通知: interviewNo={}, candidate={}, time={}",
                interviewNo, interview.getCandidateName(), interview.getPlannedTime());
    }

    private Interview getByNo(String interviewNo) {
        Interview interview = interviewMapper.selectOne(
                new LambdaQueryWrapper<Interview>().eq(Interview::getInterviewNo, interviewNo));
        if (interview == null) throw new BusinessException("面试记录不存在: " + interviewNo);
        return interview;
    }
}