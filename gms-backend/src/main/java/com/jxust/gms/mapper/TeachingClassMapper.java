package com.jxust.gms.mapper;

import com.jxust.gms.entity.Student;
import com.jxust.gms.entity.TeachingClass;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TeachingClassMapper {

    List<TeachingClass> selectPage(@Param("semesterId") Long semesterId, @Param("teacherId") Long teacherId,
                                   @Param("keyword") String keyword,
                                   @Param("offset") int offset, @Param("size") int size);

    long countPage(@Param("semesterId") Long semesterId, @Param("teacherId") Long teacherId,
                   @Param("keyword") String keyword);

    TeachingClass selectById(@Param("tcId") Long tcId);

    List<TeachingClass> selectByTeacher(@Param("teacherId") Long teacherId);

    int countBySemesterAndCourse(@Param("semesterId") Long semesterId, @Param("courseId") Long courseId);

    int insert(TeachingClass tc);

    int update(TeachingClass tc);

    int deleteById(@Param("tcId") Long tcId);

    int countGrades(@Param("tcId") Long tcId);

    List<Student> selectStudents(@Param("tcId") Long tcId);

    int countPending();

    int countBySemester(@Param("semesterId") Long semesterId);

    List<TeachingClass> selectConflicts(@Param("semesterId") Long semesterId, @Param("dayOfWeek") Integer dayOfWeek,
                                        @Param("startPeriod") Integer startPeriod, @Param("endPeriod") Integer endPeriod);

    List<TeachingClass> selectStudentOverlap(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId,
                                             @Param("excludeTcId") Long excludeTcId, @Param("dayOfWeek") Integer dayOfWeek,
                                             @Param("startPeriod") Integer startPeriod, @Param("endPeriod") Integer endPeriod);

    int updateSchedule(@Param("tcId") Long tcId, @Param("dayOfWeek") Integer dayOfWeek, @Param("startPeriod") Integer startPeriod,
                       @Param("endPeriod") Integer endPeriod, @Param("room") String room, @Param("schedule") String schedule);

    int updateStatusOnly(@Param("tcId") Long tcId, @Param("status") Integer status);

    List<com.jxust.gms.vo.ScheduleItemVO> selectTeacherSchedule(@Param("teacherId") Long teacherId, @Param("semesterId") Long semesterId);

    List<com.jxust.gms.vo.ScheduleItemVO> selectStudentSchedule(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);
}
