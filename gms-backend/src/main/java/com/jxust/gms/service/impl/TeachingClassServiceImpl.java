package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.TeachingClassDTO;
import com.jxust.gms.entity.Course;
import com.jxust.gms.entity.Semester;
import com.jxust.gms.entity.Student;
import com.jxust.gms.entity.TeachingClass;
import com.jxust.gms.entity.Teacher;
import com.jxust.gms.mapper.CourseMapper;
import com.jxust.gms.mapper.EnrollmentMapper;
import com.jxust.gms.mapper.GradeMapper;
import com.jxust.gms.mapper.SemesterMapper;
import com.jxust.gms.mapper.TeachingClassMapper;
import com.jxust.gms.mapper.TeacherMapper;
import com.jxust.gms.service.TeachingClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TeachingClassServiceImpl implements TeachingClassService {

    private final TeachingClassMapper teachingClassMapper;
    private final SemesterMapper semesterMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final GradeMapper gradeMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final com.jxust.gms.service.ScheduleValidator scheduleValidator;

    @Override
    public PageResult<TeachingClass> page(Long semesterId, Long teacherId, String keyword, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        long total = teachingClassMapper.countPage(semesterId, teacherId, keyword);
        List<TeachingClass> records = teachingClassMapper.selectPage(semesterId, teacherId, keyword,
                (page - 1) * size, size);
        return PageResult.of(total, page, size, records);
    }

    private void validateRatio(TeachingClassDTO dto) {
        BigDecimal sum = dto.getUsualRatio().add(dto.getMidtermRatio()).add(dto.getFinalRatio());
        if (sum.compareTo(BigDecimal.ONE) != 0) {
            throw new BizException(40001, "平时、期中、期末比例之和必须为 100%");
        }
        for (BigDecimal r : List.of(dto.getUsualRatio(), dto.getMidtermRatio(), dto.getFinalRatio())) {
            if (r.compareTo(BigDecimal.ZERO) < 0 || r.compareTo(BigDecimal.ONE) > 0) {
                throw new BizException(40001, "比例必须在 0～1 之间");
            }
            if (r.stripTrailingZeros().scale() > 2) {
                throw new BizException(40001, "比例最多保留两位小数");
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(TeachingClassDTO dto) {
        validateRatio(dto);
        Semester semester = semesterMapper.selectById(dto.getSemesterId());
        Course course = courseMapper.selectById(dto.getCourseId());
        if (semester == null || course == null) {
            throw new BizException(40401, "学期或课程不存在");
        }
        Teacher teacher = teacherMapper.selectById(dto.getTeacherId());
        if (teacher == null) {
            throw new BizException(40401, "任课教师不存在");
        }
        if (dto.getCapacity() != null && dto.getCapacity() < 1) {
            throw new BizException(40001, "容量必须大于 0");
        }
        int seq = teachingClassMapper.countBySemesterAndCourse(
                dto.getSemesterId(), dto.getCourseId()) + 1;
        String tcCode = String.format("%s-%s-%02d",
                semester.getSemesterCode(), course.getCourseCode(), seq);
        TeachingClass entity = dto.toEntity();
        entity.setSchedule(scheduleValidator.validateAndFormat(dto.getSemesterId(), dto.getTeacherId(), null,
                dto.getDayOfWeek(), dto.getStartPeriod(), dto.getEndPeriod(), dto.getRoom(), dto.getSchedule()));
        entity.setRoom(entity.getRoom() == null ? null : entity.getRoom().trim());
        entity.setTcCode(tcCode);
        if (entity.getCapacity() == null) {
            entity.setCapacity(60);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        teachingClassMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, TeachingClassDTO dto) {
        TeachingClass exist = teachingClassMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "教学班不存在");
        }
        validateRatio(dto);
        if (semesterMapper.selectById(dto.getSemesterId()) == null
                || courseMapper.selectById(dto.getCourseId()) == null
                || teacherMapper.selectById(dto.getTeacherId()) == null) {
            throw new BizException(40401, "学期、课程或任课教师不存在");
        }
        boolean ratioChanged = exist.getUsualRatio().compareTo(dto.getUsualRatio()) != 0
                || exist.getMidtermRatio().compareTo(dto.getMidtermRatio()) != 0
                || exist.getFinalRatio().compareTo(dto.getFinalRatio()) != 0;
        if (ratioChanged && hasLockedGrades(gradeMapper.selectStatusCounts(id))) {
            throw new BizException(40901, "该教学班存在待审核或已通过的成绩，不能修改成绩比例");
        }
        int enrolled = enrollmentMapper.countActive(id);
        if (dto.getCapacity() != null && dto.getCapacity() < enrolled) {
            throw new BizException(40901, "容量不能小于当前已选人数（" + enrolled + " 人）");
        }
        if (!exist.getSemesterId().equals(dto.getSemesterId()) && enrolled > 0) {
            throw new BizException(40901, "该教学班已有学生选课，不能更换学期");
        }
        TeachingClass entity = dto.toEntity();
        entity.setSchedule(scheduleValidator.validateAndFormat(dto.getSemesterId(), dto.getTeacherId(), id,
                dto.getDayOfWeek(), dto.getStartPeriod(), dto.getEndPeriod(), dto.getRoom(), dto.getSchedule()));
        entity.setRoom(entity.getRoom() == null ? null : entity.getRoom().trim());
        entity.setTcId(id);
        entity.setTcCode(exist.getTcCode());
        if (entity.getCapacity() == null) {
            entity.setCapacity(exist.getCapacity());
        }
        if (entity.getStatus() == null) {
            entity.setStatus(exist.getStatus());
        }
        teachingClassMapper.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (teachingClassMapper.selectById(id) == null) {
            throw new BizException(40401, "教学班不存在");
        }
        if (teachingClassMapper.countGrades(id) > 0) {
            throw new BizException(40901, "该教学班已产生成绩记录，不能删除");
        }
        if (enrollmentMapper.countActive(id) > 0) {
            throw new BizException(40901, "该教学班已有学生选课，不能删除");
        }
        teachingClassMapper.deleteById(id);
    }

    @Override
    public List<Student> listStudents(Long tcId, Long userId, String role) {
        TeachingClass tc = teachingClassMapper.selectById(tcId);
        if (tc == null) {
            throw new BizException(40401, "教学班不存在");
        }
        if ("TEACHER".equals(role)) {
            Teacher teacher = teacherMapper.selectByUserId(userId);
            if (teacher == null || !tc.getTeacherId().equals(teacher.getTeacherId())) {
                throw new BizException(40301, "只能查看本人教学班的学生名单");
            }
        }
        return teachingClassMapper.selectStudents(tcId);
    }

    private boolean hasLockedGrades(List<Map<String, Object>> counts) {
        for (Map<String, Object> row : counts) {
            String status = String.valueOf(row.get("status"));
            if ("SUBMITTED".equals(status) || "APPROVED".equals(status)) {
                return true;
            }
        }
        return false;
    }
}
