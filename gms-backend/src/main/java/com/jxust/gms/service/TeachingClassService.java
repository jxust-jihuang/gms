package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.TeachingClassDTO;
import com.jxust.gms.entity.Student;
import com.jxust.gms.entity.TeachingClass;

import java.util.List;

public interface TeachingClassService {

    PageResult<TeachingClass> page(Long semesterId, Long teacherId, String keyword, int page, int size);

    void create(TeachingClassDTO dto);

    void update(Long id, TeachingClassDTO dto);

    void delete(Long id);

    List<Student> listStudents(Long tcId, Long userId, String role);
}
