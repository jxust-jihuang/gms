package com.jxust.gms.mapper;

import com.jxust.gms.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudentMapper {

    List<Student> selectPage(@Param("classId") Long classId, @Param("keyword") String keyword,
                             @Param("offset") int offset, @Param("size") int size);

    long countPage(@Param("classId") Long classId, @Param("keyword") String keyword);

    Student selectById(@Param("studentId") Long studentId);

    Student selectByUserId(@Param("userId") Long userId);

    Student selectByNo(@Param("studentNo") String studentNo);

    int existsByNo(@Param("studentNo") String studentNo);

    int insert(Student student);

    int update(Student student);

    int deleteById(@Param("studentId") Long studentId);

    int insertBatch(@Param("list") List<Student> list);

    List<Student> selectByClassId(@Param("classId") Long classId);

    int countGrades(@Param("studentId") Long studentId);
}
