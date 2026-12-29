package com.jxust.gms.controller;

import com.jxust.gms.common.SecurityUtils;
import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.common.result.Result;
import com.jxust.gms.dto.TeachingClassDTO;
import com.jxust.gms.entity.Student;
import com.jxust.gms.entity.Teacher;
import com.jxust.gms.entity.TeachingClass;
import com.jxust.gms.mapper.TeacherMapper;
import com.jxust.gms.service.TeachingClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/teaching-classes")
@RequiredArgsConstructor
public class TeachingClassController {

    private final TeachingClassService teachingClassService;
    private final TeacherMapper teacherMapper;

    @GetMapping
    public Result<PageResult<TeachingClass>> page(@RequestParam(required = false) Long semesterId,
                                                  @RequestParam(required = false) Long teacherId,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        // 教师只能查看本人任教的教学班，忽略前端传入的 teacherId
        if ("TEACHER".equals(SecurityUtils.role())) {
            Teacher teacher = teacherMapper.selectByUserId(SecurityUtils.userId());
            if (teacher == null) {
                throw new BizException(40301, "当前账号未关联教师档案");
            }
            teacherId = teacher.getTeacherId();
        }
        return Result.ok(teachingClassService.page(semesterId, teacherId, keyword, page, size));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid TeachingClassDTO dto) {
        teachingClassService.create(dto);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid TeachingClassDTO dto) {
        teachingClassService.update(id, dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        teachingClassService.delete(id);
        return Result.ok();
    }

    @GetMapping("/{id}/students")
    public Result<List<Student>> students(@PathVariable Long id) {
        return Result.ok(teachingClassService.listStudents(id, SecurityUtils.userId(), SecurityUtils.role()));
    }
}
