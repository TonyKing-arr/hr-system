package com.hr.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.attendance.dto.OvertimeApplicationDTO;
import com.hr.attendance.dto.OvertimeQueryDTO;
import com.hr.attendance.entity.OvertimeRequest;
import com.hr.attendance.mapper.OvertimeRequestMapper;
import com.hr.attendance.service.OvertimeService;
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
public class OvertimeServiceImpl implements OvertimeService {

    private final OvertimeRequestMapper overtimeRequestMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String applyOvertime(OvertimeApplicationDTO dto) {
        OvertimeRequest entity = new OvertimeRequest();
        BeanUtils.copyProperties(dto, entity);
        entity.setOvertimeNo("OT" + SnowflakeIdGenerator.nextIdStr());
        entity.setOvertimeHours(calculateOvertimeHours(dto));
        entity.setApprovalStatus("PENDING");
        entity.setStatus("ACTIVE");

        overtimeRequestMapper.insert(entity);
        log.info("加班申请: overtimeNo={}, personId={}", entity.getOvertimeNo(), dto.getPersonId());
        return entity.getOvertimeNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveOvertime(String overtimeNo, String approvalResult, String comment) {
        OvertimeRequest entity = overtimeRequestMapper.selectOne(
                new LambdaQueryWrapper<OvertimeRequest>().eq(OvertimeRequest::getOvertimeNo, overtimeNo));
        if (entity == null) throw new BusinessException("加班申请不存在");
        entity.setApprovalStatus(approvalResult);
        entity.setStatus("APPROVED".equals(approvalResult) ? "APPROVED" : "REJECTED");
        overtimeRequestMapper.updateById(entity);
        log.info("加班审批: overtimeNo={}, result={}", overtimeNo, approvalResult);
    }

    @Override
    public List<OvertimeApplicationDTO> queryOvertimeHistory(OvertimeQueryDTO dto) {
        LambdaQueryWrapper<OvertimeRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(dto.getPersonId() != null, OvertimeRequest::getPersonId, dto.getPersonId())
                .eq(dto.getStatus() != null, OvertimeRequest::getStatus, dto.getStatus())
                .orderByDesc(OvertimeRequest::getCreateTime);

        return overtimeRequestMapper.selectList(wrapper).stream().map(e -> {
            OvertimeApplicationDTO result = new OvertimeApplicationDTO();
            BeanUtils.copyProperties(e, result);
            return result;
        }).collect(Collectors.toList());
    }

    @Override
    public Double calculateOvertimeHours(OvertimeApplicationDTO dto) {
        if (dto.getStartTime() == null || dto.getEndTime() == null) return 0.0;
        long minutes = ChronoUnit.MINUTES.between(dto.getStartTime(), dto.getEndTime());
        return Math.round(minutes / 30.0) * 0.5;
    }
}