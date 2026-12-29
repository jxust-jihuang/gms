package com.jxust.gms.controller;

import com.jxust.gms.common.SecurityUtils;
import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.Result;
import com.jxust.gms.dto.EnrollDTO;
import com.jxust.gms.entity.Student;
import com.jxust.gms.mapper.StudentMapper;
import com.jxust.gms.service.EnrollmentService;
import com.jxust.gms.vo.EnrollVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final StudentMapper studentMapper;

    private Long currentStudentId() {
        Student student = studentMapper.selectByUserId(SecurityUtils.userId());
        if (student == null) {
            throw new BizException(40301, "当前账号未关联学生档案");
        }
        return student.getStudentId();
    }

    @GetMapping("/available")
    public Result<List<EnrollVO>> available(@RequestParam(required = false) Long semesterId) {
        return Result.ok(enrollmentService.listAvailable(currentStudentId(), semesterId));
    }

    @PostMapping
    public Result<Void> enroll(@RequestBody @Valid EnrollDTO dto) {
        enrollmentService.enroll(currentStudentId(), dto.getTcId());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> drop(@PathVariable Long id) {
        enrollmentService.drop(currentStudentId(), id);
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<List<EnrollVO>> my(@RequestParam(required = false) Long semesterId) {
        return Result.ok(enrollmentService.listMy(currentStudentId(), semesterId));
    }
}
