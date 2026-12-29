package com.jxust.gms.security;

import com.jxust.gms.entity.SysUser;
import com.jxust.gms.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser u = userMapper.selectByUsername(username);
        if (u == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        LoginUser user = new LoginUser();
        user.setUserId(u.getUserId());
        user.setUsername(u.getUsername());
        user.setPassword(u.getPassword());
        user.setRealName(u.getRealName());
        user.setRole(u.getRole());
        user.setStatus(u.getStatus());
        user.setAuthorities(List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole())));
        return user;
    }
}
