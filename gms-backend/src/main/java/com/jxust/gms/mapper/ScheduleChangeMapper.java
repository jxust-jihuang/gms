package com.jxust.gms.mapper;

import com.jxust.gms.entity.ScheduleChange;
import com.jxust.gms.vo.ScheduleChangeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ScheduleChangeMapper {
    int insert(ScheduleChange sc);

    int updateReview(ScheduleChange sc);

    int updateStatus(@Param("changeId") Long changeId, @Param("status") String status);

    int rejectOtherPending(@Param("tcId") Long tcId, @Param("excludeId") Long excludeId);

    ScheduleChange selectById(@Param("changeId") Long changeId);

    int countPendingByTc(@Param("tcId") Long tcId);

    int countByStatus(@Param("status") String status);

    List<ScheduleChangeVO> selectMy(@Param("applicantId") Long applicantId, @Param("status") String status);

    List<ScheduleChangeVO> selectAdminPage(@Param("semesterId") Long semesterId, @Param("status") String status,
                                           @Param("offset") int offset, @Param("size") int size);

    long countAdmin(@Param("semesterId") Long semesterId, @Param("status") String status);
}
