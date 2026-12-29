package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.UserSaveDTO;
import com.jxust.gms.entity.SysUser;

public interface UserService {

    PageResult<SysUser> page(String keyword, String role, int page, int size);

    void create(UserSaveDTO dto);

    void update(Long id, UserSaveDTO dto);

    void changeStatus(Long id, Integer status);

    void resetPassword(Long id);
}
