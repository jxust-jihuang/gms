package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.TeacherSaveDTO;
import com.jxust.gms.entity.SysUser;
import com.jxust.gms.entity.Teacher;
import com.jxust.gms.mapper.CollegeMapper;
import com.jxust.gms.mapper.TeacherMapper;
import com.jxust.gms.mapper.UserMapper;
import com.jxust.gms.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;
    private final CollegeMapper collegeMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${gms.init-password}")
    private String initPassword;

    @Override
    public PageResult<Teacher> page(Long collegeId, String keyword, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        long total = teacherMapper.countPage(collegeId, keyword);
        List<Teacher> records = teacherMapper.selectPage(collegeId, keyword, (page - 1) * size, size);
        return PageResult.of(total, page, size, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(TeacherSaveDTO dto) {
        if (teacherMapper.existsByNo(dto.getTeacherNo()) > 0) {
            throw new BizException(40901, "工号已存在");
        }
        if (collegeMapper.selectById(dto.getCollegeId()) == null) {
            throw new BizException(40401, "所属学院不存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getTeacherNo());
        user.setRealName(dto.getRealName());
        user.setRole("TEACHER");
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(1);
        user.setPassword(passwordEncoder.encode(initPassword));
        userMapper.insert(user);

        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(dto, teacher);
        teacher.setUserId(user.getUserId());
        teacherMapper.insert(teacher);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, TeacherSaveDTO dto) {
        Teacher exist = teacherMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "教师不存在");
        }
        if (collegeMapper.selectById(dto.getCollegeId()) == null) {
            throw new BizException(40401, "所属学院不存在");
        }
        SysUser user = new SysUser();
        user.setUserId(exist.getUserId());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        userMapper.update(user);

        exist.setCollegeId(dto.getCollegeId());
        exist.setTitle(dto.getTitle());
        teacherMapper.update(exist);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Teacher exist = teacherMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "教师不存在");
        }
        if (teacherMapper.countTeachingClasses(id) > 0) {
            throw new BizException(40901, "该教师仍有教学班，不能删除");
        }
        teacherMapper.deleteById(id);
        userMapper.deleteById(exist.getUserId());
    }
}
