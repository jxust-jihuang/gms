package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.entity.ClassInfo;
import com.jxust.gms.entity.College;
import com.jxust.gms.entity.Major;
import com.jxust.gms.entity.Semester;
import com.jxust.gms.mapper.ClassInfoMapper;
import com.jxust.gms.mapper.CollegeMapper;
import com.jxust.gms.mapper.MajorMapper;
import com.jxust.gms.mapper.SemesterMapper;
import com.jxust.gms.service.BaseDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BaseDataServiceImpl implements BaseDataService {

    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final ClassInfoMapper classInfoMapper;
    private final SemesterMapper semesterMapper;

    // ==================== 学院 ====================
    @Override
    public List<College> listColleges() {
        return collegeMapper.selectList();
    }

    @Override
    public void createCollege(College college) {
        if (collegeMapper.countByCodeExcept(college.getCollegeCode(), null) > 0) {
            throw new BizException(40901, "学院代码已存在");
        }
        collegeMapper.insert(college);
    }

    @Override
    public void updateCollege(Long id, College college) {
        College exist = collegeMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "学院不存在");
        }
        if (collegeMapper.countByCodeExcept(college.getCollegeCode(), id) > 0) {
            throw new BizException(40901, "学院代码已存在");
        }
        college.setCollegeId(id);
        collegeMapper.update(college);
    }

    @Override
    public void deleteCollege(Long id) {
        if (collegeMapper.selectById(id) == null) {
            throw new BizException(40401, "学院不存在");
        }
        if (collegeMapper.countMajors(id) > 0 || collegeMapper.countTeachers(id) > 0
                || collegeMapper.countCourses(id) > 0) {
            throw new BizException(40901, "该学院下存在专业、教师或课程，不能删除");
        }
        collegeMapper.deleteById(id);
    }

    // ==================== 专业 ====================
    @Override
    public List<Major> listMajors(Long collegeId) {
        return majorMapper.selectList(collegeId);
    }

    @Override
    public void createMajor(Major major) {
        if (majorMapper.countByCodeExcept(major.getMajorCode(), null) > 0) {
            throw new BizException(40901, "专业代码已存在");
        }
        if (collegeMapper.selectById(major.getCollegeId()) == null) {
            throw new BizException(40401, "所属学院不存在");
        }
        if (major.getDuration() == null) {
            major.setDuration(4);
        }
        majorMapper.insert(major);
    }

    @Override
    public void updateMajor(Long id, Major major) {
        if (majorMapper.selectById(id) == null) {
            throw new BizException(40401, "专业不存在");
        }
        if (majorMapper.countByCodeExcept(major.getMajorCode(), id) > 0) {
            throw new BizException(40901, "专业代码已存在");
        }
        if (collegeMapper.selectById(major.getCollegeId()) == null) {
            throw new BizException(40401, "所属学院不存在");
        }
        if (major.getDuration() == null) {
            major.setDuration(4);
        }
        major.setMajorId(id);
        majorMapper.update(major);
    }

    @Override
    public void deleteMajor(Long id) {
        if (majorMapper.selectById(id) == null) {
            throw new BizException(40401, "专业不存在");
        }
        if (majorMapper.countClasses(id) > 0) {
            throw new BizException(40901, "该专业下存在班级，不能删除");
        }
        majorMapper.deleteById(id);
    }

    // ==================== 班级 ====================
    @Override
    public List<ClassInfo> listClasses(Long majorId, Integer gradeYear) {
        return classInfoMapper.selectList(majorId, gradeYear);
    }

    @Override
    public void createClass(ClassInfo classInfo) {
        if (classInfoMapper.countByCodeExcept(classInfo.getClassCode(), null) > 0) {
            throw new BizException(40901, "班级代码已存在");
        }
        if (majorMapper.selectById(classInfo.getMajorId()) == null) {
            throw new BizException(40401, "所属专业不存在");
        }
        classInfoMapper.insert(classInfo);
    }

    @Override
    public void updateClass(Long id, ClassInfo classInfo) {
        if (classInfoMapper.selectById(id) == null) {
            throw new BizException(40401, "班级不存在");
        }
        if (classInfoMapper.countByCodeExcept(classInfo.getClassCode(), id) > 0) {
            throw new BizException(40901, "班级代码已存在");
        }
        if (majorMapper.selectById(classInfo.getMajorId()) == null) {
            throw new BizException(40401, "所属专业不存在");
        }
        classInfo.setClassId(id);
        classInfoMapper.update(classInfo);
    }

    @Override
    public void deleteClass(Long id) {
        if (classInfoMapper.selectById(id) == null) {
            throw new BizException(40401, "班级不存在");
        }
        if (classInfoMapper.countStudents(id) > 0) {
            throw new BizException(40901, "该班级下存在学生，不能删除");
        }
        classInfoMapper.deleteById(id);
    }

    // ==================== 学期 ====================
    @Override
    public List<Semester> listSemesters() {
        return semesterMapper.selectList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createSemester(Semester semester) {
        if (semesterMapper.countByCodeExcept(semester.getSemesterCode(), null) > 0) {
            throw new BizException(40901, "学期编号已存在");
        }
        if (!semester.getEndDate().isAfter(semester.getStartDate())) {
            throw new BizException(40001, "结束日期必须晚于开学日期");
        }
        boolean current = semester.getIsCurrent() != null && semester.getIsCurrent() == 1;
        if (current) {
            semesterMapper.clearCurrent();
            semester.setIsCurrent(1);
        } else {
            semester.setIsCurrent(0);
        }
        semesterMapper.insert(semester);
    }

    @Override
    public void updateSemester(Long id, Semester semester) {
        if (semesterMapper.selectById(id) == null) {
            throw new BizException(40401, "学期不存在");
        }
        if (semesterMapper.countByCodeExcept(semester.getSemesterCode(), id) > 0) {
            throw new BizException(40901, "学期编号已存在");
        }
        if (!semester.getEndDate().isAfter(semester.getStartDate())) {
            throw new BizException(40001, "结束日期必须晚于开学日期");
        }
        semester.setSemesterId(id);
        semesterMapper.update(semester);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setCurrentSemester(Long id) {
        if (semesterMapper.selectById(id) == null) {
            throw new BizException(40401, "学期不存在");
        }
        semesterMapper.clearCurrent();
        semesterMapper.setCurrent(id);
    }
}
