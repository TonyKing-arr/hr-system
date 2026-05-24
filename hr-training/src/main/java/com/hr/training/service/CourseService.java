package com.hr.training.service;

import com.hr.training.dto.*;
import java.util.List;

public interface CourseService {
    String createCourse(CourseCreateDTO dto);
    void updateCourse(String courseCode, CourseUpdateDTO dto);
    void publishCourse(String courseCode);
    void cancelCourse(String courseCode, String reason);
    List<CourseDTO> listCourses(CourseQueryDTO query);
    CourseDetailDTO getCourseDetail(String courseCode);
    String enrollCourse(String courseCode, Long personId);
    void withdrawEnrollment(String enrollmentId);
    List<EnrollmentDTO> getCourseEnrollments(String courseCode);
}