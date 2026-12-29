package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.ScheduleChangeDTO;
import com.jxust.gms.vo.ScheduleChangeVO;

import java.util.List;

public interface ScheduleChangeService {
    void apply(Long userId, ScheduleChangeDTO dto);

    void cancel(Long userId, Long changeId);

    List<ScheduleChangeVO> myList(Long userId, String status);

    PageResult<ScheduleChangeVO> adminList(Long semesterId, String status, int page, int size);

    int pendingCount();

    void review(Long reviewerId, Long changeId, Boolean approved, String comment);
}
