package com.jxust.gms.mapper;

import com.jxust.gms.entity.GradeLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GradeLogMapper {

    int insertBatch(@Param("list") List<GradeLog> list);

    List<GradeLog> selectByGradeId(@Param("gradeId") Long gradeId);

    /** 为教学班写入一条状态类日志（SUBMIT/APPROVE/REJECT），grade_id 取该班第一条成绩 */
    int insertStatusLog(@Param("tcId") Long tcId, @Param("action") String action,
                        @Param("operatorId") Long operatorId, @Param("comment") String comment);

    int insertReviewLog(@Param("tcId") Long tcId, @Param("action") String action,
                        @Param("operatorId") Long operatorId, @Param("comment") String comment);
}
