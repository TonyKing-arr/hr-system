package com.hr.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.common.dto.PageDTO;
import com.hr.common.exception.BusinessException;
import com.hr.training.dto.*;
import com.hr.training.entity.Course;
import com.hr.training.mapper.CourseMapper;
import com.hr.training.service.CourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createCourse(CourseDTO dto) {
        Course course = new Course();
        BeanUtils.copyProperties(dto, course);
        course.setCourseCode("CS" + System.currentTimeMillis());
        course.setStatus("DRAFT");
        course.setEnrolledCount(0);
        courseMapper.insert(course);
        log.info("创建课程: courseCode={}, name={}", course.getCourseCode(), dto.getCourseName());
        return course.getCourseCode();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishCourse(String courseCode) {
        Course course = getByCode(courseCode);
        if (!"DRAFT".equals(course.getStatus())) throw new BusinessException("仅草稿状态可发布");
        course.setStatus("PUBLISHED");
        courseMapper.updateById(course);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeCourse(String courseCode) {
        Course course = getByCode(courseCode);
        course.setStatus("CLOSED");
        courseMapper.updateById(course);
    }

    @Override
    public PageDTO<CourseDTO> listCourses(CourseQueryDTO query) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getTenantId() != null, Course::getTenantId, query.getTenantId())
                .eq(query.getStatus() != null, Course::getStatus, query.getStatus())
                .eq(query.getCourseType() != null, Course::getCourseType, query.getCourseType())
                .eq(query.getCategory() != null, Course::getCategory, query.getCategory())
                .like(query.getKeyword() != null, Course::getCourseName, query.getKeyword())
                .orderByDesc(Course::getCreateTime);

        Page<Course> page = new Page<>(query.getCurrent(), query.getSize());
        Page<Course> result = courseMapper.selectPage(page, wrapper);

        List<CourseDTO> dtos = result.getRecords().stream().map(c -> {
            CourseDTO dto = new CourseDTO();
            BeanUtils.copyProperties(c, dto);
            return dto;
        }).collect(Collectors.toList());
        return PageDTO.of(result.getCurrent(), result.getSize(), result.getTotal(), dtos);
    }

    @Override
    public CourseDTO getCourseDetail(String courseCode) {
        Course course = getByCode(courseCode);
        CourseDTO dto = new CourseDTO();
        BeanUtils.copyProperties(course, dto);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enrollCourse(String courseCode, Long personId) {
        Course course = getByCode(courseCode);
        if (course.getEnrolledCount() >= course.getMaxParticipants()) {
            throw new BusinessException("课程已满员");
        }
        course.setEnrolledCount(course.getEnrolledCount() + 1);
        courseMapper.updateById(course);
    }

    private Course getByCode(String courseCode) {
        Course course = courseMapper.selectOne(
                new LambdaQueryWrapper<Course>().eq(Course::getCourseCode, courseCode));
        if (course == null) throw new BusinessException("课程不存在: " + courseCode);
        return course;
    }
}