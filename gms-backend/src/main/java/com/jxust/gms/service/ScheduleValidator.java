package com.jxust.gms.service;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.entity.TeachingClass;
import com.jxust.gms.mapper.TeachingClassMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/** 结构化排课校验：节次合法性、教师时间冲突、教室占用冲突 */
@Component
@RequiredArgsConstructor
public class ScheduleValidator {

    private final TeachingClassMapper teachingClassMapper;

    public static final String[] DAY_NAMES = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    public String formatSchedule(Integer day, Integer start, Integer end, String room) {
        return String.format("%s %d-%d节 %s", DAY_NAMES[day], start, end, room);
    }

    /** 校验四个字段完整性、范围、教师与教室冲突，返回拼接好的 schedule 字符串；全空时返回原 schedule */
    public String validateAndFormat(Long semesterId, Long teacherId, Long excludeTcId,
                                    Integer day, Integer start, Integer end, String room, String rawSchedule) {
        boolean allEmpty = day == null && start == null && end == null && !StringUtils.hasText(room);
        if (allEmpty) {
            return rawSchedule;
        }
        if (day == null || start == null || end == null || !StringUtils.hasText(room)) {
            throw new BizException(40001, "排课信息需完整填写：星期、开始节次、结束节次和教室");
        }
        if (day < 1 || day > 7) {
            throw new BizException(40001, "星期必须在 1～7 之间");
        }
        if (start < 1 || end > 12 || start > end) {
            throw new BizException(40001, "节次范围不正确（应在 1～12 节之间且开始节次不大于结束节次）");
        }
        if (end - start + 1 > 4) {
            throw new BizException(40001, "单次连排节次不能超过 4 节");
        }
        List<TeachingClass> conflicts = teachingClassMapper.selectConflicts(semesterId, day, start, end);
        for (TeachingClass c : conflicts) {
            if (excludeTcId != null && c.getTcId().equals(excludeTcId)) {
                continue;
            }
            if (c.getTeacherId().equals(teacherId)) {
                throw new BizException(40901, String.format("任课教师时间冲突：与《%s》上课时间重叠（%s）",
                        c.getCourseName(), formatSchedule(c.getDayOfWeek(), c.getStartPeriod(), c.getEndPeriod(), c.getRoom())));
            }
            if (c.getRoom().equals(room.trim())) {
                throw new BizException(40901, String.format("教室占用冲突：教室 %s 在该时段已被《%s》使用",
                        room.trim(), c.getCourseName()));
            }
        }
        return formatSchedule(day, start, end, room.trim());
    }

    public void validateStudentConflict(Long studentId, Long semesterId, Long excludeTcId,
                                        Integer day, Integer start, Integer end, String courseName) {
        if (day == null || start == null || end == null) {
            return;
        }
        List<TeachingClass> overlaps = teachingClassMapper.selectStudentOverlap(studentId, semesterId, excludeTcId, day, start, end);
        if (!overlaps.isEmpty()) {
            TeachingClass o = overlaps.get(0);
            throw new BizException(40901, String.format("上课时间冲突：所选《%s》与已选课程《%s》在%s %d-%d节重叠",
                    courseName, o.getCourseName(), DAY_NAMES[day], o.getStartPeriod(), o.getEndPeriod()));
        }
    }
}
