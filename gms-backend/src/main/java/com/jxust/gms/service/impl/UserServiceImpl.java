package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.UserSaveDTO;
import com.jxust.gms.entity.SysUser;
import com.jxust.gms.mapper.UserMapper;
import com.jxust.gms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${gms.init-password}")
    private String initPassword;

    @Override
    public PageResult<SysUser> page(String keyword, String role, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        int offset = (page - 1) * size;
        long total = userMapper.countPage(keyword, role);
        List<SysUser> records = userMapper.selectPage(keyword, role, offset, size);
        return PageResult.of(total, page, size, records);
    }

    @Override
    public void create(UserSaveDTO dto) {
        if (userMapper.selectByUsername(dto.getUsername()) != null) {
            throw new BizException(40901, "登录名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername().trim());
        user.setRealName(dto.getRealName());
        user.setRole(dto.getRole());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        String raw = StringUtils.hasText(dto.getPassword()) ? dto.getPassword() : initPassword;
        if (raw.length() < 6 || raw.length() > 20) {
            throw new BizException(40001, "密码长度须为 6～20 位");
        }
        user.setPassword(passwordEncoder.encode(raw));
        userMapper.insert(user);
    }

    @Override
    public void update(Long id, UserSaveDTO dto) {
        SysUser exist = userMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "用户不存在");
        }
        if (!exist.getUsername().equals(dto.getUsername())
                && userMapper.countByUsernameExcept(dto.getUsername(), id) > 0) {
            throw new BizException(40901, "登录名已存在");
        }
        exist.setUsername(dto.getUsername().trim());
        exist.setRealName(dto.getRealName());
        exist.setRole(dto.getRole());
        exist.setPhone(dto.getPhone());
        exist.setEmail(dto.getEmail());
        exist.setStatus(dto.getStatus() == null ? exist.getStatus() : dto.getStatus());
        userMapper.update(exist);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(40001, "状态参数不合法");
        }
        SysUser exist = userMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "用户不存在");
        }
        if ("admin".equals(exist.getUsername()) && status == 0) {
            throw new BizException(40901, "系统管理员账号不能停用");
        }
        userMapper.updateStatus(id, status);
    }

    @Override
    public void resetPassword(Long id) {
        SysUser exist = userMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "用户不存在");
        }
        userMapper.updatePassword(id, passwordEncoder.encode(initPassword));
    }
}
