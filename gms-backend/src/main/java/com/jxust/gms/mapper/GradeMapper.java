package com.jxust.gms.mapper;

import com.jxust.gms.entity.Grade;
import com.jxust.gms.vo.GradeSheetVO;
import com.jxust.gms.vo.PendingReviewVO;
import com.jxust.gms.vo.ScoreDistVO;
import com.jxust.gms.vo.StudentGradeVO;
import com.jxust.gms.vo.ClassRankVO;
import com.jxust.gms.vo.GpaVO;
import com.jxust.gms.vo.TcStatsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface GradeMapper {

    /** 按教学班查询成绩单（含学号、姓名、班级） */
    List<GradeSheetVO> selectSheet(@Param("tcId") Long tcId);

    /** 批量保存草稿：不存在则插入，存在且可编辑则更新 */
    int insertOrUpdateBatch(@Param("list") List<Grade> list);

    /** 本次涉及的学生中已锁定（待审核或已通过）的成绩数量 */
    int countLocked(@Param("tcId") Long tcId, @Param("studentIds") List<Long> studentIds);

    /** 在选学生中尚未完成成绩录入的人数 */
    int countIncomplete(@Param("tcId") Long tcId);

    /** 按原状态批量更新状态，返回实际更新行数 */
    int updateStatus(@Param("tcId") Long tcId,
                     @Param("fromStatus") List<String> fromStatus,
                     @Param("toStatus") String toStatus,
                     @Param("operatorId") Long operatorId,
                     @Param("time") LocalDateTime time);

    /** 审核待审核记录：result 为 APPROVED 或 REJECTED */
    int review(@Param("tcId") Long tcId,
               @Param("result") String result,
               @Param("reviewerId") Long reviewerId,
               @Param("comment") String comment,
               @Param("time") LocalDateTime time);

    /** 教学班分数段分布 */
    List<ScoreDistVO> selectDistribution(@Param("tcId") Long tcId);

    /** 学生查询本人已发布成绩 */
    List<StudentGradeVO> selectMyGrades(@Param("studentId") Long studentId,
                                        @Param("semesterId") Long semesterId);

    /** 学生各学期平均学分绩点 */
    List<GpaVO> selectGpa(@Param("studentId") Long studentId);

    /** 教学班成绩状态计数 */
    List<Map<String, Object>> selectStatusCounts(@Param("tcId") Long tcId);

    /** 教学班已通过成绩的统计指标 */
    TcStatsVO selectTcStats(@Param("tcId") Long tcId);

    /** 待审核教学班分页 */
    List<PendingReviewVO> selectPendingClasses(@Param("semesterId") Long semesterId,
                                               @Param("offset") int offset, @Param("size") int size);

    long countPendingClasses(@Param("semesterId") Long semesterId);

    /** 教学班最近一次驳回意见 */
    String selectLatestRejectComment(@Param("tcId") Long tcId);

    /** 班级加权平均分排名 */
    List<ClassRankVO> selectClassRanking(@Param("classId") Long classId,
                                         @Param("semesterId") Long semesterId);
}
