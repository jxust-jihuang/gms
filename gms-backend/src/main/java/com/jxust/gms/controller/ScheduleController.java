package com.jxust.gms.controller;

import com.jxust.gms.common.SecurityUtils;
import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.Result;
import com.jxust.gms.entity.Student;
import com.jxust.gms.entity.Teacher;
import com.jxust.gms.mapper.StudentMapper;
import com.jxust.gms.mapper.TeacherMapper;
import com.jxust.gms.mapper.TeachingClassMapper;
import com.jxust.gms.vo.ScheduleItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final TeachingClassMapper teachingClassMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;

    @GetMapping("/my")
    public Result<List<ScheduleItemVO>> mySchedule(@RequestParam(required = false) Long semesterId) {
        String role = SecurityUtils.role();
        if ("TEACHER".equals(role)) {
            Teacher t = teacherMapper.selectByUserId(SecurityUtils.userId());
            if (t == null) throw new BizException(40401, "未找到教师档案");
            return Result.ok(teachingClassMapper.selectTeacherSchedule(t.getTeacherId(), semesterId));
        }
        if ("STUDENT".equals(role)) {
            Student s = studentMapper.selectByUserId(SecurityUtils.userId());
            if (s == null) throw new BizException(40401, "未找到学生档案");
            return Result.ok(teachingClassMapper.selectStudentSchedule(s.getStudentId(), semesterId));
        }
        return Result.ok(List.of());
    }
}
