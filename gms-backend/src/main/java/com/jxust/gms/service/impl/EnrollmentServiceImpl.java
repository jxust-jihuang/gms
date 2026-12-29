package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.entity.CourseEnrollment;
import com.jxust.gms.entity.TeachingClass;
import com.jxust.gms.mapper.EnrollmentMapper;
import com.jxust.gms.mapper.GradeMapper;
import com.jxust.gms.mapper.SemesterMapper;
import com.jxust.gms.mapper.TeachingClassMapper;
import com.jxust.gms.service.EnrollmentService;
import com.jxust.gms.vo.EnrollVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentMapper enrollmentMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final GradeMapper gradeMapper;
    private final SemesterMapper semesterMapper;
    private final com.jxust.gms.service.ScheduleValidator scheduleValidator;

    @Override
    public List<EnrollVO> listAvailable(Long studentId, Long semesterId) {
        Long sid = semesterId;
        if (sid == null) {
            var current = semesterMapper.selectCurrent();
            if (current != null) {
                sid = current.getSemesterId();
            }
        }
        return enrollmentMapper.selectAvailable(sid, studentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enroll(Long studentId, Long tcId) {
        TeachingClass tc = teachingClassMapper.selectById(tcId);
        if (tc == null) {
            throw new BizException(40401, "教学班不存在");
        }
        if (tc.getStatus() != null && tc.getStatus() == 3) {
            throw new BizException(40901, "该教学班已停课，不能选课");
        }
        if (tc.getStatus() == null || tc.getStatus() != 1) {
            throw new BizException(40901, "该教学班已结课，不能选课");
        }
        if (hasLockedGrades(gradeMapper.selectStatusCounts(tcId))) {
            throw new BizException(40901, "该教学班成绩已提交，不能再选课");
        }
        CourseEnrollment exist = enrollmentMapper.selectByTcAndStudent(tcId, studentId);
        if (exist != null && exist.getStatus() != null && exist.getStatus() == 1) {
            throw new BizException(40901, "不能重复选课");
        }
        scheduleValidator.validateStudentConflict(studentId, tc.getSemesterId(), tcId,
                tc.getDayOfWeek(), tc.getStartPeriod(), tc.getEndPeriod(), tc.getCourseName());
        int active = enrollmentMapper.countActive(tcId);
        if (active >= tc.getCapacity()) {
            throw new BizException(40901, "教学班名额已满");
        }
        if (exist != null) {
            // 曾经退选过，重新选课时恢复原记录（受 (tc_id, student_id) 唯一索引约束）
            enrollmentMapper.reactivate(exist.getEnrollId());
        } else {
            CourseEnrollment e = new CourseEnrollment();
            e.setTcId(tcId);
            e.setStudentId(studentId);
            enrollmentMapper.insert(e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void drop(Long studentId, Long enrollId) {
        CourseEnrollment e = enrollmentMapper.selectById(enrollId);
        if (e == null || !e.getStudentId().equals(studentId)) {
            throw new BizException(40401, "选课记录不存在");
        }
        if (e.getStatus() == null || e.getStatus() != 1) {
            throw new BizException(40901, "该课程已退选");
        }
        if (hasLockedGrades(gradeMapper.selectStatusCounts(e.getTcId()))) {
            throw new BizException(40901, "该教学班成绩已提交，不能退选");
        }
        if (enrollmentMapper.dropById(enrollId, studentId) == 0) {
            throw new BizException(40901, "退选失败，请刷新后重试");
        }
    }

    @Override
    public List<EnrollVO> listMy(Long studentId, Long semesterId) {
        return enrollmentMapper.selectMy(studentId, semesterId);
    }

    private boolean hasLockedGrades(List<Map<String, Object>> counts) {
        for (Map<String, Object> row : counts) {
            String status = String.valueOf(row.get("status"));
            if ("SUBMITTED".equals(status) || "APPROVED".equals(status) || "REJECTED".equals(status)) {
                return true;
            }
        }
        return false;
    }
}
