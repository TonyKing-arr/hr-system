package com.hr.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hr.training.entity.Course;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {
}