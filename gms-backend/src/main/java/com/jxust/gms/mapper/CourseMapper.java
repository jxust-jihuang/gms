package com.jxust.gms.mapper;

import com.jxust.gms.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseMapper {

    List<Course> selectPage(@Param("keyword") String keyword, @Param("courseType") String courseType,
                            @Param("offset") int offset, @Param("size") int size);

    long countPage(@Param("keyword") String keyword, @Param("courseType") String courseType);

    Course selectById(@Param("courseId") Long courseId);

    int countByCodeExcept(@Param("courseCode") String courseCode, @Param("courseId") Long courseId);

    int insert(Course course);

    int update(Course course);

    int deleteById(@Param("courseId") Long courseId);

    int countTeachingClasses(@Param("courseId") Long courseId);
}
