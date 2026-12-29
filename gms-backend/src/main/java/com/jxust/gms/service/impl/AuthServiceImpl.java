package com.jxust.gms.service.impl;

import com.jxust.gms.common.JwtUtil;
import com.jxust.gms.common.SecurityUtils;
import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.dto.LoginDTO;
import com.jxust.gms.dto.PasswordDTO;
import com.jxust.gms.entity.SysUser;
import com.jxust.gms.mapper.UserMapper;
import com.jxust.gms.security.LoginUser;
import com.jxust.gms.service.AuthService;
import com.jxust.gms.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 账号不存在、已停用或密码不匹配时，统一抛出认证异常，由全局异常处理器返回“用户名或密码错误”
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
        LoginUser loginUser = (LoginUser) auth.getPrincipal();
        String token = jwtUtil.generateToken(loginUser.getUserId(), loginUser.getRole());
        userMapper.updateLastLoginTime(loginUser.getUserId(), LocalDateTime.now());
        return new LoginVO(token, loginUser.getUserId(), loginUser.getUsername(),
                loginUser.getRealName(), loginUser.getRole());
    }

    @Override
    public void logout() {
        // JWT 为无状态令牌，退出登录由前端清除令牌完成，服务端无需保存会话
    }

    @Override
    public LoginVO getCurrentUser() {
        Long userId = SecurityUtils.userId();
        SysUser u = userMapper.selectById(userId);
        if (u == null) {
            throw new BizException(40101, "账号不存在");
        }
        return new LoginVO(null, u.getUserId(), u.getUsername(), u.getRealName(), u.getRole());
    }

    @Override
    public void changePassword(PasswordDTO dto, Long userId) {
        SysUser u = userMapper.selectById(userId);
        if (u == null) {
            throw new BizException(40101, "账号不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), u.getPassword())) {
            throw new BizException(40001, "原密码不正确");
        }
        if (passwordEncoder.matches(dto.getNewPassword(), u.getPassword())) {
            throw new BizException(40001, "新密码不能与原密码相同");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(dto.getNewPassword()));
    }
}
