package com.jxust.gms.mapper;

import com.jxust.gms.entity.College;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CollegeMapper {

    List<College> selectList();

    College selectById(@Param("collegeId") Long collegeId);

    int countByCodeExcept(@Param("collegeCode") String collegeCode, @Param("collegeId") Long collegeId);

    int insert(College college);

    int update(College college);

    int deleteById(@Param("collegeId") Long collegeId);

    int countMajors(@Param("collegeId") Long collegeId);

    int countTeachers(@Param("collegeId") Long collegeId);

    int countCourses(@Param("collegeId") Long collegeId);
}
