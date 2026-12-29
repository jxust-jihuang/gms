package com.jxust.gms.mapper;

import com.jxust.gms.entity.Semester;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SemesterMapper {

    List<Semester> selectList();

    Semester selectCurrent();

    Semester selectById(@Param("semesterId") Long semesterId);

    int countByCodeExcept(@Param("semesterCode") String semesterCode, @Param("semesterId") Long semesterId);

    int insert(Semester semester);

    int update(Semester semester);

    int clearCurrent();

    int setCurrent(@Param("semesterId") Long semesterId);
}
