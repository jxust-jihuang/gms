package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.entity.Course;
import com.jxust.gms.mapper.CollegeMapper;
import com.jxust.gms.mapper.CourseMapper;
import com.jxust.gms.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private static final Set<String> TYPES = Set.of("必修", "选修", "通识");

    private final CourseMapper courseMapper;
    private final CollegeMapper collegeMapper;

    @Override
    public PageResult<Course> page(String keyword, String courseType, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        long total = courseMapper.countPage(keyword, courseType);
        List<Course> records = courseMapper.selectPage(keyword, courseType, (page - 1) * size, size);
        return PageResult.of(total, page, size, records);
    }

    private void validate(Course course, Long excludeId) {
        if (courseMapper.countByCodeExcept(course.getCourseCode(), excludeId) > 0) {
            throw new BizException(40901, "课程编号已存在");
        }
        if (!TYPES.contains(course.getCourseType())) {
            throw new BizException(40001, "课程性质只能为必修、选修或通识");
        }
        if (course.getCredit() == null || course.getCredit().compareTo(new BigDecimal("0.5")) < 0
                || course.getCredit().compareTo(new BigDecimal("12")) > 0) {
            throw new BizException(40001, "学分必须在 0.5～12 之间");
        }
        if (course.getHours() == null || course.getHours() <= 0) {
            throw new BizException(40001, "学时必须大于 0");
        }
        if (collegeMapper.selectById(course.getCollegeId()) == null) {
            throw new BizException(40401, "开课学院不存在");
        }
    }

    @Override
    public void create(Course course) {
        validate(course, null);
        if (course.getStatus() == null) {
            course.setStatus(1);
        }
        courseMapper.insert(course);
    }

    @Override
    public void update(Long id, Course course) {
        if (courseMapper.selectById(id) == null) {
            throw new BizException(40401, "课程不存在");
        }
        validate(course, id);
        if (course.getStatus() == null) {
            course.setStatus(1);
        }
        course.setCourseId(id);
        courseMapper.update(course);
    }

    @Override
    public void delete(Long id) {
        if (courseMapper.selectById(id) == null) {
            throw new BizException(40401, "课程不存在");
        }
        if (courseMapper.countTeachingClasses(id) > 0) {
            throw new BizException(40901, "该课程已开设教学班，不能删除");
        }
        courseMapper.deleteById(id);
    }
}
