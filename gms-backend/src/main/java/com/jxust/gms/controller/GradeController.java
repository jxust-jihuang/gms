package com.jxust.gms.controller;

import com.jxust.gms.common.SecurityUtils;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.common.result.Result;
import com.jxust.gms.dto.GradeSaveDTO;
import com.jxust.gms.dto.ReviewDTO;
import com.jxust.gms.service.GradeService;
import com.jxust.gms.vo.GpaVO;
import com.jxust.gms.vo.GradeSheetRespVO;
import com.jxust.gms.vo.PendingReviewVO;
import com.jxust.gms.vo.StudentGradeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @GetMapping("/sheet/{tcId}")
    public Result<GradeSheetRespVO> sheet(@PathVariable Long tcId) {
        return Result.ok(gradeService.getSheet(tcId, SecurityUtils.userId(), SecurityUtils.role()));
    }

    @PutMapping("/sheet/{tcId}")
    public Result<Void> saveDraft(@PathVariable Long tcId, @RequestBody @Valid GradeSaveDTO dto) {
        gradeService.saveDraft(tcId, dto.getItems(), SecurityUtils.userId());
        return Result.ok();
    }

    @PostMapping("/sheet/{tcId}/submit")
    public Result<Void> submit(@PathVariable Long tcId) {
        gradeService.submit(tcId, SecurityUtils.userId());
        return Result.ok();
    }

    @PostMapping("/sheet/{tcId}/import")
    public Result<String> importExcel(@PathVariable Long tcId, @RequestParam("file") MultipartFile file) {
        return Result.ok(gradeService.importExcel(tcId, file, SecurityUtils.userId()));
    }

    @GetMapping("/sheet/{tcId}/export")
    public ResponseEntity<byte[]> exportExcel(@PathVariable Long tcId) {
        byte[] data = gradeService.exportExcel(tcId, SecurityUtils.userId(), SecurityUtils.role());
        String filename = URLEncoder.encode("教学班成绩单_" + tcId + ".xlsx", StandardCharsets.UTF_8)
                .replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .body(data);
    }

    @GetMapping("/review/pending")
    public Result<PageResult<PendingReviewVO>> pending(@RequestParam(required = false) Long semesterId,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        return Result.ok(gradeService.listPending(semesterId, page, size));
    }

    @PostMapping("/review/{tcId}")
    public Result<Void> review(@PathVariable Long tcId, @RequestBody @Valid ReviewDTO dto) {
        gradeService.review(tcId, dto, SecurityUtils.userId());
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<List<StudentGradeVO>> my(@RequestParam(required = false) Long semesterId) {
        return Result.ok(gradeService.listMyGrades(SecurityUtils.userId(), semesterId));
    }

    @GetMapping("/my/transcript")
    public Result<List<Map<String, Object>>> transcript(@RequestParam(required = false) Long semesterId) {
        return Result.ok(gradeService.getTranscript(SecurityUtils.userId(), semesterId));
    }

    @GetMapping("/my/gpa")
    public Result<List<GpaVO>> gpa() {
        return Result.ok(gradeService.getGpa(SecurityUtils.userId()));
    }
}
