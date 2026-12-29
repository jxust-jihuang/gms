package com.jxust.gms.controller;

import com.jxust.gms.common.result.Result;
import com.jxust.gms.service.StatsService;
import com.jxust.gms.vo.ClassRankVO;
import com.jxust.gms.vo.TcStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/teaching-class/{tcId}")
    public Result<TcStatsVO> classDistribution(@PathVariable Long tcId) {
        return Result.ok(statsService.classDistribution(tcId));
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(statsService.overview());
    }

    @GetMapping("/semester/{semesterId}")
    public Result<Map<String, Object>> semester(@PathVariable Long semesterId) {
        return Result.ok(statsService.semesterAnalysis(semesterId));
    }

    @GetMapping("/class/{classId}/ranking")
    public Result<List<ClassRankVO>> ranking(@PathVariable Long classId,
                                             @RequestParam(required = false) Long semesterId) {
        return Result.ok(statsService.classRanking(classId, semesterId));
    }
}
