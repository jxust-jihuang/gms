package com.jxust.gms.mapper;

import com.jxust.gms.entity.ExamArrangement;
import com.jxust.gms.vo.ExamVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExamMapper {
    int insert(ExamArrangement exam);

    int update(ExamArrangement exam);

    int deleteById(@Param("examId") Long examId);

    ExamArrangement selectById(@Param("examId") Long examId);

    List<ExamArrangement> selectRoomConflicts(@Param("examDate") String examDate, @Param("room") String room,
                                              @Param("startTime") String startTime, @Param("endTime") String endTime);

    int countStudentConflicts(@Param("tcId") Long tcId, @Param("examDate") String examDate,
                              @Param("startTime") String startTime, @Param("endTime") String endTime,
                              @Param("excludeExamId") Long excludeExamId);

    List<ExamVO> selectAdminPage(@Param("semesterId") Long semesterId, @Param("keyword") String keyword,
                                 @Param("offset") int offset, @Param("size") int size);

    long countAdmin(@Param("semesterId") Long semesterId, @Param("keyword") String keyword);

    List<ExamVO> selectMy(@Param("role") String role, @Param("userId") Long userId, @Param("semesterId") Long semesterId);
}
