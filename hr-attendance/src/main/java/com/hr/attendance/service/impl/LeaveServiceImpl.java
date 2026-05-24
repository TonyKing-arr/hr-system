package com.hr.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.attendance.dto.LeaveApplicationDTO;
import com.hr.attendance.dto.LeaveBalanceDTO;
import com.hr.attendance.dto.LeaveQueryDTO;
import com.hr.attendance.entity.LeaveRequest;
import com.hr.attendance.mapper.LeaveRequestMapper;
import com.hr.attendance.mapper.MonthlyAttendanceMapper;
import com.hr.attendance.service.LeaveService;
import com.hr.common.exception.BusinessException;
import com.hr.common.utils.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestMapper leaveRequestMapper;
    private final MonthlyAttendanceMapper monthlyAttendanceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String applyLeave(LeaveApplicationDTO dto) {
        if (!validateLeaveDays(dto)) {
            throw new BusinessException("请假天数不符合规定");
        }

        LeaveRequest entity = new LeaveRequest();
        BeanUtils.copyProperties(dto, entity);
        entity.setLeaveNo("LV" + SnowflakeIdGenerator.nextIdStr());
        entity.setApprovalStatus("PENDING");
        entity.setStatus("ACTIVE");
        entity.setApplyTime(LocalDateTime.now());
        entity.setTotalDays(ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1.0);

        leaveRequestMapper.insert(entity);
        log.info("请假申请: leaveNo={}, personId={}", entity.getLeaveNo(), dto.getPersonId());
        return entity.getLeaveNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveLeave(String leaveNo, String approvalResult, String comment) {
        LeaveRequest entity = leaveRequestMapper.selectOne(
                new LambdaQueryWrapper<LeaveRequest>().eq(LeaveRequest::getLeaveNo, leaveNo));
        if (entity == null) throw new BusinessException("请假申请不存在");
        entity.setApprovalStatus(approvalResult);
        entity.setStatus("APPROVED".equals(approvalResult) ? "APPROVED" : "REJECTED");
        leaveRequestMapper.updateById(entity);
        log.info("请假审批: leaveNo={}, result={}", leaveNo, approvalResult);
    }

    @Override
    public List<LeaveBalanceDTO> queryLeaveBalance(Long personId, String year) {
        // 默认假期余额
        LeaveBalanceDTO balance = new LeaveBalanceDTO();
        balance.setPersonId(personId);
        balance.setYear(year);
        balance.setAnnualLeaveTotal(5.0);
        balance.setAnnualLeaveRemaining(5.0);
        balance.setSickLeaveTotal(12.0);
        balance.setSickLeaveRemaining(12.0);
        balance.setPersonalLeaveTotal(3.0);
        balance.setPersonalLeaveRemaining(3.0);
        return List.of(balance);
    }

    @Override
    public List<LeaveApplicationDTO> queryLeaveHistory(LeaveQueryDTO dto) {
        LambdaQueryWrapper<LeaveRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(dto.getPersonId() != null, LeaveRequest::getPersonId, dto.getPersonId())
                .eq(dto.getLeaveType() != null, LeaveRequest::getLeaveType, dto.getLeaveType())
                .eq(dto.getStatus() != null, LeaveRequest::getStatus, dto.getStatus())
                .orderByDesc(LeaveRequest::getCreateTime);

        return leaveRequestMapper.selectList(wrapper).stream().map(e -> {
            LeaveApplicationDTO result = new LeaveApplicationDTO();
            BeanUtils.copyProperties(e, result);
            return result;
        }).collect(Collectors.toList());
    }

    @Override
    public boolean validateLeaveDays(LeaveApplicationDTO dto) {
        if (dto.getStartDate() == null || dto.getEndDate() == null) return false;
        if (dto.getEndDate().isBefore(dto.getStartDate())) return false;
        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        return days > 0 && days <= 30;
    }
}