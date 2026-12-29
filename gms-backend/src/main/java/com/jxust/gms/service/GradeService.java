package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.GradeItemDTO;
import com.jxust.gms.dto.ReviewDTO;
import com.jxust.gms.vo.GpaVO;
import com.jxust.gms.vo.GradeSheetRespVO;
import com.jxust.gms.vo.PendingReviewVO;
import com.jxust.gms.vo.StudentGradeVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface GradeService {

    GradeSheetRespVO getSheet(Long tcId, Long userId, String role);

    void saveDraft(Long tcId, List<GradeItemDTO> items, Long userId);

    void submit(Long tcId, Long userId);

    String importExcel(Long tcId, MultipartFile file, Long userId);

    byte[] exportExcel(Long tcId, Long userId, String role);

    PageResult<PendingReviewVO> listPending(Long semesterId, int page, int size);

    void review(Long tcId, ReviewDTO dto, Long adminId);

    List<StudentGradeVO> listMyGrades(Long userId, Long semesterId);

    List<Map<String, Object>> getTranscript(Long userId, Long semesterId);

    List<GpaVO> getGpa(Long userId);
}
