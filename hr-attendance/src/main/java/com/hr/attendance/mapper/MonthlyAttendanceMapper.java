package com.hr.attendance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hr.attendance.entity.MonthlyAttendance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MonthlyAttendanceMapper extends BaseMapper<MonthlyAttendance> {
}