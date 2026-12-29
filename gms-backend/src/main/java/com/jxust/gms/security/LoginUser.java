package com.jxust.gms.security;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Data
public class LoginUser implements UserDetails {

    private Long userId;
    private String username;
    private String password;
    private String realName;
    private String role;
    private Integer status;
    private Collection<? extends GrantedAuthority> authorities = List.of();

    public LoginUser() {
    }

    public LoginUser(Long userId, String role) {
        this.userId = userId;
        this.role = role;
    }

    @Override
    public boolean isEnabled() {
        return status == null || status == 1;
    }
}
