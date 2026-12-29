package com.jxust.gms.mapper;

import com.jxust.gms.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper {

    SysUser selectByUsername(@Param("username") String username);

    SysUser selectById(@Param("userId") Long userId);

    List<SysUser> selectPage(@Param("keyword") String keyword, @Param("role") String role,
                             @Param("offset") int offset, @Param("size") int size);

    long countPage(@Param("keyword") String keyword, @Param("role") String role);

    int countByUsernameExcept(@Param("username") String username, @Param("userId") Long userId);

    int insert(SysUser user);

    int update(SysUser user);

    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);

    int updatePassword(@Param("userId") Long userId, @Param("password") String password);

    int updateLastLoginTime(@Param("userId") Long userId, @Param("time") LocalDateTime time);

    int deleteById(@Param("userId") Long userId);
}
