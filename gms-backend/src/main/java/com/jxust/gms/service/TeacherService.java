package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.TeacherSaveDTO;
import com.jxust.gms.entity.Teacher;

public interface TeacherService {

    PageResult<Teacher> page(Long collegeId, String keyword, int page, int size);

    void create(TeacherSaveDTO dto);

    void update(Long id, TeacherSaveDTO dto);

    void delete(Long id);
}
