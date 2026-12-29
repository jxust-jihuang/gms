package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.NoticeDTO;
import com.jxust.gms.entity.Notice;
import com.jxust.gms.mapper.NoticeMapper;
import com.jxust.gms.service.NoticeService;
import com.jxust.gms.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    @Override
    public PageResult<NoticeVO> page(Long userId, String role, String noticeType, boolean onlyUnread, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        boolean isAdmin = "ADMIN".equals(role);
        long total = noticeMapper.countVisible(userId, role, isAdmin, noticeType, onlyUnread);
        List<NoticeVO> records = noticeMapper.selectVisible(userId, role, isAdmin, noticeType, onlyUnread, (page - 1) * size, size);
        return PageResult.of(total, page, size, records);
    }

    @Override
    public NoticeVO detail(Long userId, String role, Long noticeId) {
        // 打开详情即记为已读，再返回列表首条以保证一致性：直接标记已读后查一次
        noticeMapper.markRead(noticeId, userId);
        List<NoticeVO> list = noticeMapper.selectVisible(userId, role, "ADMIN".equals(role), null, false, 0, 500);
        return list.stream().filter(n -> n.getNoticeId().equals(noticeId)).findFirst()
                .orElseThrow(() -> new BizException(40401, "通知不存在"));
    }

    @Override
    public int unreadCount(Long userId, String role) {
        return noticeMapper.countUnread(userId, role);
    }

    @Override
    public void markAllRead(Long userId, String role) {
        noticeMapper.markAllRead(userId, role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long publisherId, NoticeDTO dto) {
        Notice n = new Notice();
        n.setTitle(dto.getTitle().trim());
        n.setContent(dto.getContent().trim());
        String type = StringUtils.hasText(dto.getNoticeType()) ? dto.getNoticeType() : "NOTICE";
        n.setNoticeType(type);
        String target = StringUtils.hasText(dto.getTargetType()) ? dto.getTargetType() : "ALL";
        n.setTargetType(target);
        if ("ROLE".equals(target)) {
            if (!StringUtils.hasText(dto.getTargetRole())) {
                throw new BizException(40001, "请选择接收角色（教师/学生/管理员）");
            }
            n.setTargetRole(dto.getTargetRole());
        } else if ("TC".equals(target)) {
            if (dto.getTcId() == null) {
                throw new BizException(40001, "请选择接收的教学班");
            }
            n.setTcId(dto.getTcId());
        } else {
            n.setTargetType("ALL");
        }
        n.setPublisherId(publisherId);
        noticeMapper.insert(n);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long noticeId) {
        if (noticeMapper.selectById(noticeId) == null) {
            throw new BizException(40401, "通知不存在");
        }
        noticeMapper.deleteById(noticeId);
    }
}
