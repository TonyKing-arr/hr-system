package com.hr.attendance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.attendance.dto.ScheduleRequest;
import com.hr.attendance.dto.ScheduleResult;
import com.hr.attendance.entity.Schedule;
import com.hr.attendance.entity.Shift;
import com.hr.attendance.mapper.ScheduleMapper;
import com.hr.attendance.mapper.ShiftMapper;
import com.hr.attendance.service.ScheduleService;
import com.hr.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleMapper scheduleMapper;
    private final ShiftMapper shiftMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ScheduleResult> generateSchedule(ScheduleRequest request) {
        List<ScheduleResult> results = new ArrayList<>();
        LocalDate current = request.getStartDate();
        LocalDate end = request.getEndDate();

        // 获取默认班次
        Shift defaultShift = shiftMapper.selectOne(
                new LambdaQueryWrapper<Shift>()
                        .eq(Shift::getTenantId, request.getTenantId())
                        .eq(Shift::getStatus, "ACTIVE")
                        .last("LIMIT 1"));

        for (Long personId : request.getPersonIds()) {
            current = request.getStartDate();
            while (!current.isAfter(end)) {
                Schedule schedule = new Schedule();
                schedule.setTenantId(request.getTenantId());
                schedule.setPersonId(personId);
                schedule.setOrgId(request.getOrgId());
                schedule.setShiftId(defaultShift != null ? defaultShift.getId() : null);
                schedule.setScheduleDate(current);
                schedule.setScheduleType(request.getScheduleType() != null ? request.getScheduleType() : "NORMAL");
                schedule.setScheduleStatus("DRAFT");
                scheduleMapper.insert(schedule);

                ScheduleResult result = new ScheduleResult();
                result.setPersonId(personId);
                result.setScheduleDate(current);
                result.setShiftId(schedule.getShiftId());
                result.setScheduleType(schedule.getScheduleType());
                results.add(result);

                current = current.plusDays(1);
            }
        }

        log.info("排班生成: tenantId={}, personCount={}, dateRange=[{}, {}]",
                request.getTenantId(), request.getPersonIds().size(), request.getStartDate(), request.getEndDate());
        return results;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishSchedule(Long scheduleId) {
        Schedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) throw new BusinessException("排班不存在");
        schedule.setScheduleStatus("PUBLISHED");
        scheduleMapper.updateById(schedule);

        // 批量发布同日程的所有排班
        List<Schedule> sameDay = scheduleMapper.selectList(
                new LambdaQueryWrapper<Schedule>()
                        .eq(Schedule::getScheduleDate, schedule.getScheduleDate())
                        .eq(Schedule::getTenantId, schedule.getTenantId())
                        .eq(Schedule::getScheduleStatus, "DRAFT"));
        for (Schedule s : sameDay) {
            s.setScheduleStatus("PUBLISHED");
            scheduleMapper.updateById(s);
        }
        log.info("排班发布: scheduleDate={}", schedule.getScheduleDate());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustSchedule(Long scheduleId, ScheduleRequest.Adjustment adjustment) {
        Schedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) throw new BusinessException("排班不存在");

        if (adjustment.getNewShiftId() != null) {
            schedule.setShiftId(adjustment.getNewShiftId());
        }
        if (adjustment.getNewScheduleType() != null) {
            schedule.setScheduleType(adjustment.getNewScheduleType());
        }
        scheduleMapper.updateById(schedule);
        log.info("排班调整: scheduleId={}, reason={}", scheduleId, adjustment.getReason());
    }
}