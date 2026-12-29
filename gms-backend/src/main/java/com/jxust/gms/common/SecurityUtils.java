package com.jxust.gms.common;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser user)) {
            throw new BizException(40101, "未登录或令牌已过期");
        }
        return user;
    }

    public static Long userId() {
        return currentUser().getUserId();
    }

    public static String role() {
        return currentUser().getRole();
    }
}
