package com.jxust.gms.service;

import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.NoticeDTO;
import com.jxust.gms.vo.NoticeVO;

public interface NoticeService {
    PageResult<NoticeVO> page(Long userId, String role, String noticeType, boolean onlyUnread, int page, int size);

    NoticeVO detail(Long userId, String role, Long noticeId);

    int unreadCount(Long userId, String role);

    void markAllRead(Long userId, String role);

    void publish(Long publisherId, NoticeDTO dto);

    void delete(Long noticeId);
}
