package com.jxust.gms.controller;

import com.jxust.gms.common.SecurityUtils;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.common.result.Result;
import com.jxust.gms.dto.ScheduleChangeDTO;
import com.jxust.gms.dto.ScheduleReviewDTO;
import com.jxust.gms.service.ScheduleChangeService;
import com.jxust.gms.vo.ScheduleChangeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/schedule-changes")
@RequiredArgsConstructor
public class ScheduleChangeController {

    private final ScheduleChangeService scheduleChangeService;

    @PostMapping
    public Result<Void> apply(@Valid @RequestBody ScheduleChangeDTO dto) {
        scheduleChangeService.apply(SecurityUtils.userId(), dto);
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<List<ScheduleChangeVO>> my(@RequestParam(required = false) String status) {
        return Result.ok(scheduleChangeService.myList(SecurityUtils.userId(), status));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        scheduleChangeService.cancel(SecurityUtils.userId(), id);
        return Result.ok();
    }

    @GetMapping("/admin/list")
    public Result<PageResult<ScheduleChangeVO>> adminList(@RequestParam(required = false) Long semesterId,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(scheduleChangeService.adminList(semesterId, status, page, size));
    }

    @GetMapping("/admin/pending-count")
    public Result<Integer> pendingCount() {
        return Result.ok(scheduleChangeService.pendingCount());
    }

    @PutMapping("/admin/{id}/review")
    public Result<Void> review(@PathVariable Long id, @Valid @RequestBody ScheduleReviewDTO dto) {
        scheduleChangeService.review(SecurityUtils.userId(), id, dto.getApproved(), dto.getComment());
        return Result.ok();
    }
}
