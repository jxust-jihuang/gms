package com.jxust.gms.service;

import com.jxust.gms.vo.ClassRankVO;
import com.jxust.gms.vo.TcStatsVO;

import java.util.List;
import java.util.Map;

public interface StatsService {

    TcStatsVO classDistribution(Long tcId);

    Map<String, Object> overview();

    Map<String, Object> semesterAnalysis(Long semesterId);

    List<ClassRankVO> classRanking(Long classId, Long semesterId);
}
