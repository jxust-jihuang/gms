package com.jxust.gms.controller;

import com.jxust.gms.common.SecurityUtils;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.common.result.Result;
import com.jxust.gms.dto.NoticeDTO;
import com.jxust.gms.service.NoticeService;
import com.jxust.gms.vo.NoticeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public Result<PageResult<NoticeVO>> page(@RequestParam(required = false) String noticeType,
                                             @RequestParam(defaultValue = "false") boolean onlyUnread,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return Result.ok(noticeService.page(SecurityUtils.userId(), SecurityUtils.role(), noticeType, onlyUnread, page, size));
    }

    @GetMapping("/unread-count")
    public Result<Integer> unreadCount() {
        return Result.ok(noticeService.unreadCount(SecurityUtils.userId(), SecurityUtils.role()));
    }

    @GetMapping("/{id}")
    public Result<NoticeVO> detail(@PathVariable Long id) {
        return Result.ok(noticeService.detail(SecurityUtils.userId(), SecurityUtils.role(), id));
    }

    @PutMapping("/read-all")
    public Result<Void> readAll() {
        noticeService.markAllRead(SecurityUtils.userId(), SecurityUtils.role());
        return Result.ok();
    }

    @PostMapping
    public Result<Void> publish(@Valid @RequestBody NoticeDTO dto) {
        noticeService.publish(SecurityUtils.userId(), dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.ok();
    }
}
