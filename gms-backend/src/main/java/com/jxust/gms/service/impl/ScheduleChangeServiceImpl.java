package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.ScheduleChangeDTO;
import com.jxust.gms.entity.Notice;
import com.jxust.gms.entity.ScheduleChange;
import com.jxust.gms.entity.TeachingClass;
import com.jxust.gms.entity.Teacher;
import com.jxust.gms.mapper.GradeMapper;
import com.jxust.gms.mapper.NoticeMapper;
import com.jxust.gms.mapper.ScheduleChangeMapper;
import com.jxust.gms.mapper.TeacherMapper;
import com.jxust.gms.mapper.TeachingClassMapper;
import com.jxust.gms.service.ScheduleChangeService;
import com.jxust.gms.service.ScheduleValidator;
import com.jxust.gms.vo.ScheduleChangeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ScheduleChangeServiceImpl implements ScheduleChangeService {

    private final ScheduleChangeMapper scheduleChangeMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final TeacherMapper teacherMapper;
    private final GradeMapper gradeMapper;
    private final NoticeMapper noticeMapper;
    private final ScheduleValidator scheduleValidator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(Long userId, ScheduleChangeDTO dto) {
        Teacher teacher = teacherMapper.selectByUserId(userId);
        if (teacher == null) {
            throw new BizException(40301, "当前账号未关联教师档案");
        }
        TeachingClass tc = teachingClassMapper.selectById(dto.getTcId());
        if (tc == null) {
            throw new BizException(40401, "教学班不存在");
        }
        if (!tc.getTeacherId().equals(teacher.getTeacherId())) {
            throw new BizException(40301, "只能对本人任教的教学班发起调课申请");
        }
        if (tc.getStatus() != null && tc.getStatus() == 2) {
            throw new BizException(40901, "已结课的教学班不能申请调课");
        }
        if (tc.getStatus() != null && tc.getStatus() == 3) {
            throw new BizException(40901, "该教学班已停课，无需再申请调课");
        }
        for (Map<String, Object> row : gradeMapper.selectStatusCounts(tc.getTcId())) {
            if ("APPROVED".equals(String.valueOf(row.get("status")))) {
                throw new BizException(40901, "该教学班成绩已审核通过，不能申请调课");
            }
        }
        if (scheduleChangeMapper.countPendingByTc(tc.getTcId()) > 0) {
            throw new BizException(40901, "该教学班已有待审核的调课申请，请等待审核或先撤回原申请");
        }
        boolean isStop = "STOP".equals(dto.getChangeType());
        ScheduleChange s = new ScheduleChange();
        s.setChangeNo("SG" + System.currentTimeMillis());
        s.setTcId(tc.getTcId());
        s.setApplicantId(userId);
        s.setChangeType(isStop ? "STOP" : "TIME");
        s.setOldDay(tc.getDayOfWeek());
        s.setOldStart(tc.getStartPeriod());
        s.setOldEnd(tc.getEndPeriod());
        s.setOldRoom(tc.getRoom());
        if (!isStop) {
            scheduleValidator.validateAndFormat(tc.getSemesterId(), tc.getTeacherId(), tc.getTcId(),
                    dto.getNewDay(), dto.getNewStart(), dto.getNewEnd(), dto.getNewRoom(), null);
            s.setNewDay(dto.getNewDay());
            s.setNewStart(dto.getNewStart());
            s.setNewEnd(dto.getNewEnd());
            s.setNewRoom(dto.getNewRoom().trim());
        }
        s.setReason(dto.getReason().trim());
        scheduleChangeMapper.insert(s);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long changeId) {
        ScheduleChange s = scheduleChangeMapper.selectById(changeId);
        if (s == null) {
            throw new BizException(40401, "调课申请不存在");
        }
        if (!s.getApplicantId().equals(userId)) {
            throw new BizException(40301, "只能撤回本人提交的调课申请");
        }
        if (!"PENDING".equals(s.getStatus())) {
            throw new BizException(40901, "仅待审核状态的申请可以撤回");
        }
        scheduleChangeMapper.updateStatus(changeId, "CANCELLED");
    }

    @Override
    public List<ScheduleChangeVO> myList(Long userId, String status) {
        return scheduleChangeMapper.selectMy(userId, status);
    }

    @Override
    public PageResult<ScheduleChangeVO> adminList(Long semesterId, String status, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        long total = scheduleChangeMapper.countAdmin(semesterId, status);
        List<ScheduleChangeVO> list = scheduleChangeMapper.selectAdminPage(semesterId, status, (page - 1) * size, size);
        return PageResult.of(total, page, size, list);
    }

    @Override
    public int pendingCount() {
        return scheduleChangeMapper.countByStatus("PENDING");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(Long reviewerId, Long changeId, Boolean approved, String comment) {
        ScheduleChange s = scheduleChangeMapper.selectById(changeId);
        if (s == null) {
            throw new BizException(40401, "调课申请不存在");
        }
        if (!"PENDING".equals(s.getStatus())) {
            throw new BizException(40901, "该调课申请已处理，请刷新列表");
        }
        if (!Boolean.TRUE.equals(approved) && !StringUtils.hasText(comment)) {
            throw new BizException(40001, "驳回时必须填写审核意见");
        }
        ScheduleChange upd = new ScheduleChange();
        upd.setChangeId(changeId);
        upd.setReviewerId(reviewerId);
        upd.setReviewComment(comment);
        if (!Boolean.TRUE.equals(approved)) {
            upd.setStatus("REJECTED");
            scheduleChangeMapper.updateReview(upd);
            return;
        }
        TeachingClass tc = teachingClassMapper.selectById(s.getTcId());
        if (tc == null || (tc.getStatus() != null && (tc.getStatus() == 2 || tc.getStatus() == 3))) {
            throw new BizException(40901, "该教学班已结课或已停课，无法执行调课");
        }
        boolean isStop = "STOP".equals(s.getChangeType());
        String newScheduleText;
        String oldText = formatSlot(s.getOldDay(), s.getOldStart(), s.getOldEnd(), s.getOldRoom());
        if (isStop) {
            teachingClassMapper.updateStatusOnly(tc.getTcId(), 3);
            newScheduleText = "停课（停止授课）";
        } else {
            newScheduleText = scheduleValidator.validateAndFormat(tc.getSemesterId(), tc.getTeacherId(), tc.getTcId(),
                    s.getNewDay(), s.getNewStart(), s.getNewEnd(), s.getNewRoom(), null);
            teachingClassMapper.updateSchedule(tc.getTcId(), s.getNewDay(), s.getNewStart(), s.getNewEnd(),
                    s.getNewRoom().trim(), newScheduleText);
        }
        upd.setStatus("APPROVED");
        scheduleChangeMapper.updateReview(upd);
        scheduleChangeMapper.rejectOtherPending(tc.getTcId(), changeId);

        Notice n = new Notice();
        n.setTitle((isStop ? "停课通知：《" : "调课通知：《") + tc.getCourseName() + "》" + (isStop ? "课程暂停授课" : "时间地点调整"));
        n.setContent(String.format("各位同学：《%s》（教学班 %s）已由教务处批准%s。\n原安排：%s\n调整后：%s\n申请理由：%s\n请相互转告，按最新安排到课。",
                tc.getCourseName(), tc.getTcCode(), isStop ? "停课申请" : "调课申请", oldText, newScheduleText, s.getReason()));
        n.setNoticeType("SCHEDULE");
        n.setTargetType("TC");
        n.setTcId(tc.getTcId());
        n.setPublisherId(reviewerId);
        noticeMapper.insert(n);
    }

    private String formatSlot(Integer day, Integer start, Integer end, String room) {
        if (day == null || start == null || end == null) {
            return "未排时间地点";
        }
        return String.format("%s %d-%d节 %s", ScheduleValidator.DAY_NAMES[day], start, end, room == null ? "" : room);
    }
}
