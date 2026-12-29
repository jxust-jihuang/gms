package com.jxust.gms.mapper;

import com.jxust.gms.entity.Notice;
import com.jxust.gms.vo.NoticeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoticeMapper {
    int insert(Notice notice);

    Notice selectById(@Param("noticeId") Long noticeId);

    int deleteById(@Param("noticeId") Long noticeId);

    List<NoticeVO> selectVisible(@Param("userId") Long userId, @Param("role") String role,
                                 @Param("isAdmin") boolean isAdmin,
                                 @Param("noticeType") String noticeType, @Param("onlyUnread") boolean onlyUnread,
                                 @Param("offset") int offset, @Param("size") int size);

    long countVisible(@Param("userId") Long userId, @Param("role") String role,
                      @Param("isAdmin") boolean isAdmin,
                      @Param("noticeType") String noticeType, @Param("onlyUnread") boolean onlyUnread);

    int countUnread(@Param("userId") Long userId, @Param("role") String role);

    int markRead(@Param("noticeId") Long noticeId, @Param("userId") Long userId);

    int markAllRead(@Param("userId") Long userId, @Param("role") String role);
}
