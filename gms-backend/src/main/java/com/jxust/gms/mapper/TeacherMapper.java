package com.jxust.gms.mapper;

import com.jxust.gms.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TeacherMapper {

    List<Teacher> selectPage(@Param("collegeId") Long collegeId, @Param("keyword") String keyword,
                             @Param("offset") int offset, @Param("size") int size);

    long countPage(@Param("collegeId") Long collegeId, @Param("keyword") String keyword);

    Teacher selectById(@Param("teacherId") Long teacherId);

    Teacher selectByUserId(@Param("userId") Long userId);

    Teacher selectByNo(@Param("teacherNo") String teacherNo);

    int existsByNo(@Param("teacherNo") String teacherNo);

    int insert(Teacher teacher);

    int update(Teacher teacher);

    int deleteById(@Param("teacherId") Long teacherId);

    int countTeachingClasses(@Param("teacherId") Long teacherId);
}
