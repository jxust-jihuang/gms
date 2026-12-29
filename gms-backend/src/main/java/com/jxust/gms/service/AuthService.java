package com.jxust.gms.service;

import com.jxust.gms.dto.LoginDTO;
import com.jxust.gms.dto.PasswordDTO;
import com.jxust.gms.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    void logout();

    LoginVO getCurrentUser();

    void changePassword(PasswordDTO dto, Long userId);
}
