package com.jxust.gms.controller;

import com.jxust.gms.common.SecurityUtils;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.common.result.Result;
import com.jxust.gms.dto.ExamDTO;
import com.jxust.gms.service.ExamService;
import com.jxust.gms.vo.ExamVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @GetMapping
    public Result<PageResult<ExamVO>> adminPage(@RequestParam(required = false) Long semesterId,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return Result.ok(examService.adminPage(semesterId, keyword, page, size));
    }

    @GetMapping("/my")
    public Result<List<ExamVO>> myExams(@RequestParam(required = false) Long semesterId) {
        return Result.ok(examService.myExams(SecurityUtils.role(), SecurityUtils.userId(), semesterId));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody ExamDTO dto) {
        examService.create(SecurityUtils.userId(), dto);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ExamDTO dto) {
        examService.update(id, dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        examService.delete(id);
        return Result.ok();
    }
}
