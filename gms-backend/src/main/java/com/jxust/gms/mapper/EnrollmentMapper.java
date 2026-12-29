package com.jxust.gms.mapper;

import com.jxust.gms.entity.CourseEnrollment;
import com.jxust.gms.vo.EnrollVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EnrollmentMapper {

    int insert(CourseEnrollment enrollment);

    int dropById(@Param("enrollId") Long enrollId, @Param("studentId") Long studentId);

    List<EnrollVO> selectMy(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    List<EnrollVO> selectAvailable(@Param("semesterId") Long semesterId, @Param("studentId") Long studentId);

    int countActive(@Param("tcId") Long tcId);

    int existsActive(@Param("tcId") Long tcId, @Param("studentId") Long studentId);

    CourseEnrollment selectByTcAndStudent(@Param("tcId") Long tcId, @Param("studentId") Long studentId);

    int reactivate(@Param("enrollId") Long enrollId);

    CourseEnrollment selectById(@Param("enrollId") Long enrollId);

    int countByStudentId(@Param("studentId") Long studentId);
}
