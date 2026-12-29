package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.entity.Semester;
import com.jxust.gms.entity.TeachingClass;
import com.jxust.gms.mapper.ClassInfoMapper;
import com.jxust.gms.mapper.CollegeMapper;
import com.jxust.gms.mapper.CourseMapper;
import com.jxust.gms.mapper.GradeMapper;
import com.jxust.gms.mapper.MajorMapper;
import com.jxust.gms.mapper.SemesterMapper;
import com.jxust.gms.mapper.StudentMapper;
import com.jxust.gms.mapper.TeacherMapper;
import com.jxust.gms.mapper.TeachingClassMapper;
import com.jxust.gms.service.StatsService;
import com.jxust.gms.vo.ClassRankVO;
import com.jxust.gms.vo.TcStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final TeachingClassMapper teachingClassMapper;
    private final GradeMapper gradeMapper;
    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final ClassInfoMapper classInfoMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final SemesterMapper semesterMapper;

    @Override
    public TcStatsVO classDistribution(Long tcId) {
        TeachingClass tc = teachingClassMapper.selectById(tcId);
        if (tc == null) {
            throw new BizException(40401, "教学班不存在");
        }
        TcStatsVO stats = gradeMapper.selectTcStats(tcId);
        if (stats == null) {
            stats = new TcStatsVO();
        }
        stats.setTcId(tc.getTcId());
        stats.setTcCode(tc.getTcCode());
        stats.setCourseName(tc.getCourseName());
        stats.setTeacherName(tc.getTeacherName());
        stats.setSemesterName(tc.getSemesterName());
        if (stats.getStudentCount() == null) {
            stats.setStudentCount(0);
        }
        if (stats.getAvgScore() == null) {
            stats.setAvgScore(BigDecimal.ZERO);
        }
        if (stats.getMaxScore() == null) {
            stats.setMaxScore(BigDecimal.ZERO);
        }
        if (stats.getMinScore() == null) {
            stats.setMinScore(BigDecimal.ZERO);
        }
        if (stats.getPassRate() == null) {
            stats.setPassRate(BigDecimal.ZERO);
        }
        if (stats.getExcellentRate() == null) {
            stats.setExcellentRate(BigDecimal.ZERO);
        }
        stats.setDistribution(gradeMapper.selectDistribution(tcId));
        return stats;
    }

    @Override
    public Map<String, Object> overview() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("colleges", collegeMapper.selectList().size());
        map.put("majors", majorMapper.selectList(null).size());
        map.put("classes", classInfoMapper.selectList(null, null).size());
        map.put("students", studentMapper.countPage(null, null));
        map.put("teachers", teacherMapper.countPage(null, null));
        map.put("courses", courseMapper.countPage(null, null));
        map.put("teachingClasses", teachingClassMapper.countPage(null, null, null));
        map.put("pendingClasses", teachingClassMapper.countPending());
        Semester current = semesterMapper.selectCurrent();
        map.put("currentSemester", current);
        if (current != null) {
            map.put("currentClasses", teachingClassMapper.countBySemester(current.getSemesterId()));
        } else {
            map.put("currentClasses", 0);
        }
        return map;
    }

    @Override
    public Map<String, Object> semesterAnalysis(Long semesterId) {
        Semester semester = semesterMapper.selectById(semesterId);
        if (semester == null) {
            throw new BizException(40401, "学期不存在");
        }
        List<TeachingClass> classes = teachingClassMapper.selectPage(semesterId, null, null, 0, 1000);
        int totalStudents = 0;
        BigDecimal sumScore = BigDecimal.ZERO;
        BigDecimal sumPass = BigDecimal.ZERO;
        BigDecimal sumExcellent = BigDecimal.ZERO;
        int withGrades = 0;
        for (TeachingClass tc : classes) {
            TcStatsVO s = gradeMapper.selectTcStats(tc.getTcId());
            if (s == null || s.getStudentCount() == null || s.getStudentCount() == 0) {
                continue;
            }
            withGrades++;
            int cnt = s.getStudentCount();
            totalStudents += cnt;
            sumScore = sumScore.add(s.getAvgScore().multiply(BigDecimal.valueOf(cnt)));
            sumPass = sumPass.add(s.getPassRate().multiply(BigDecimal.valueOf(cnt)));
            sumExcellent = sumExcellent.add(s.getExcellentRate().multiply(BigDecimal.valueOf(cnt)));
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("semesterId", semester.getSemesterId());
        map.put("semesterName", semester.getSemesterName());
        map.put("tcCount", classes.size());
        map.put("gradedTcCount", withGrades);
        map.put("studentCount", totalStudents);
        if (totalStudents == 0) {
            map.put("avgScore", BigDecimal.ZERO);
            map.put("passRate", BigDecimal.ZERO);
            map.put("excellentRate", BigDecimal.ZERO);
        } else {
            BigDecimal n = BigDecimal.valueOf(totalStudents);
            map.put("avgScore", sumScore.divide(n, 2, RoundingMode.HALF_UP));
            map.put("passRate", sumPass.divide(n, 2, RoundingMode.HALF_UP));
            map.put("excellentRate", sumExcellent.divide(n, 2, RoundingMode.HALF_UP));
        }
        map.put("pendingCount", gradeMapper.countPendingClasses(semesterId));
        return map;
    }

    @Override
    public List<ClassRankVO> classRanking(Long classId, Long semesterId) {
        if (classInfoMapper.selectById(classId) == null) {
            throw new BizException(40401, "班级不存在");
        }
        return gradeMapper.selectClassRanking(classId, semesterId);
    }
}
