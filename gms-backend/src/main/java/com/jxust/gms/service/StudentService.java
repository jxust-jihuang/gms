package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.StudentSaveDTO;
import com.jxust.gms.entity.Student;
import org.springframework.web.multipart.MultipartFile;

public interface StudentService {

    PageResult<Student> page(Long classId, String keyword, int page, int size);

    void create(StudentSaveDTO dto);

    void update(Long id, StudentSaveDTO dto);

    void delete(Long id);

    String importExcel(MultipartFile file);
}
