package com.jxust.gms.service;

import com.jxust.gms.entity.ClassInfo;
import com.jxust.gms.entity.College;
import com.jxust.gms.entity.Major;
import com.jxust.gms.entity.Semester;

import java.util.List;

public interface BaseDataService {

    List<College> listColleges();

    void createCollege(College college);

    void updateCollege(Long id, College college);

    void deleteCollege(Long id);

    List<Major> listMajors(Long collegeId);

    void createMajor(Major major);

    void updateMajor(Long id, Major major);

    void deleteMajor(Long id);

    List<ClassInfo> listClasses(Long majorId, Integer gradeYear);

    void createClass(ClassInfo classInfo);

    void updateClass(Long id, ClassInfo classInfo);

    void deleteClass(Long id);

    List<Semester> listSemesters();

    void createSemester(Semester semester);

    void updateSemester(Long id, Semester semester);

    void setCurrentSemester(Long id);
}
