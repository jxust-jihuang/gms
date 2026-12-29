package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.ExamDTO;
import com.jxust.gms.vo.ExamVO;

import java.util.List;

public interface ExamService {
    PageResult<ExamVO> adminPage(Long semesterId, String keyword, int page, int size);

    List<ExamVO> myExams(String role, Long userId, Long semesterId);

    void create(Long userId, ExamDTO dto);

    void update(Long examId, ExamDTO dto);

    void delete(Long examId);
}
