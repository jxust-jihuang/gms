package com.jxust.gms.service;

import com.jxust.gms.vo.EnrollVO;

import java.util.List;

public interface EnrollmentService {

    List<EnrollVO> listAvailable(Long studentId, Long semesterId);

    void enroll(Long studentId, Long tcId);

    void drop(Long studentId, Long enrollId);

    List<EnrollVO> listMy(Long studentId, Long semesterId);
}
