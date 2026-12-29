package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.entity.Course;

public interface CourseService {

    PageResult<Course> page(String keyword, String courseType, int page, int size);

    void create(Course course);

    void update(Long id, Course course);

    void delete(Long id);
}
