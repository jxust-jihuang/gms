package com.jxust.gms.mapper;

import com.jxust.gms.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClassInfoMapper {

    List<ClassInfo> selectList(@Param("majorId") Long majorId, @Param("gradeYear") Integer gradeYear);

    ClassInfo selectById(@Param("classId") Long classId);

    ClassInfo selectByCode(@Param("classCode") String classCode);

    int countByCodeExcept(@Param("classCode") String classCode, @Param("classId") Long classId);

    int insert(ClassInfo classInfo);

    int update(ClassInfo classInfo);

    int deleteById(@Param("classId") Long classId);

    int countStudents(@Param("classId") Long classId);
}
