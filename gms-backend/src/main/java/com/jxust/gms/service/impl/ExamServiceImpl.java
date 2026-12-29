package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.ExamDTO;
import com.jxust.gms.entity.ExamArrangement;
import com.jxust.gms.entity.Notice;
import com.jxust.gms.entity.TeachingClass;
import com.jxust.gms.mapper.ExamMapper;
import com.jxust.gms.mapper.NoticeMapper;
import com.jxust.gms.mapper.TeachingClassMapper;
import com.jxust.gms.service.ExamService;
import com.jxust.gms.vo.ExamVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamMapper examMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final NoticeMapper noticeMapper;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public PageResult<ExamVO> adminPage(Long semesterId, String keyword, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        long total = examMapper.countAdmin(semesterId, keyword);
        List<ExamVO> records = examMapper.selectAdminPage(semesterId, keyword, (page - 1) * size, size);
        return PageResult.of(total, page, size, records);
    }

    @Override
    public List<ExamVO> myExams(String role, Long userId, Long semesterId) {
        return examMapper.selectMy(role, userId, semesterId);
    }

    private void validateAndFill(ExamDTO dto, Long selfExamId, ExamArrangement entity) {
        String dateStr = dto.getExamDate().trim();
        String stStr = dto.getStartTime().trim();
        String etStr = dto.getEndTime().trim();
        LocalDate date;
        LocalTime st, et;
        try {
            date = LocalDate.parse(dateStr, DATE_FMT);
            st = LocalTime.parse(stStr, TIME_FMT);
            et = LocalTime.parse(etStr, TIME_FMT);
        } catch (Exception e) {
            throw new BizException(40001, "日期格式应为 yyyy-MM-dd，时间格式应为 HH:mm");
        }
        if (!dateStr.equals(date.format(DATE_FMT)) || !stStr.equals(st.format(TIME_FMT)) || !etStr.equals(et.format(TIME_FMT))) {
            throw new BizException(40001, "日期格式应为 yyyy-MM-dd，时间格式应为 HH:mm（如 09:00）");
        }
        if (!st.isBefore(et)) {
            throw new BizException(40001, "开始时间必须早于结束时间");
        }
        TeachingClass tc = teachingClassMapper.selectById(dto.getTcId());
        if (tc == null) {
            throw new BizException(40401, "教学班不存在");
        }
        String room = dto.getRoom().trim();
        List<ExamArrangement> roomConflicts = examMapper.selectRoomConflicts(dateStr, room, stStr, etStr);
        for (ExamArrangement rc : roomConflicts) {
            if (selfExamId != null && rc.getExamId().equals(selfExamId)) {
                continue;
            }
            throw new BizException(40901, String.format("考场冲突：%s 在 %s %s-%s 已被另一场考试使用（%s-%s）",
                    room, dateStr, stStr, etStr, rc.getStartTime(), rc.getEndTime()));
        }
        int stuConflicts = examMapper.countStudentConflicts(dto.getTcId(), dateStr, stStr, etStr,
                selfExamId == null ? -1L : selfExamId);
        if (stuConflicts > 0) {
            throw new BizException(40901, String.format("学生考试时间冲突：该班有 %d 名选课学生在该时段已有其他考试安排", stuConflicts));
        }
        entity.setSemesterId(tc.getSemesterId());
        entity.setTcId(tc.getTcId());
        entity.setExamName(dto.getExamName().trim());
        entity.setExamDate(dateStr);
        entity.setStartTime(stStr);
        entity.setEndTime(etStr);
        entity.setRoom(room);
        entity.setRemark(dto.getRemark());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(Long userId, ExamDTO dto) {
        ExamArrangement entity = new ExamArrangement();
        validateAndFill(dto, null, entity);
        examMapper.insert(entity);

        TeachingClass tc = teachingClassMapper.selectById(dto.getTcId());
        Notice n = new Notice();
        n.setTitle(String.format("考试通知：《%s》%s", tc.getCourseName(), entity.getExamName()));
        n.setContent(String.format("各位同学：《%s》（教学班 %s）%s 安排如下：\n考试时间：%s %s-%s\n考试地点：%s\n备注：%s\n请携带学生证/身份证提前 15 分钟到达考场。",
                tc.getCourseName(), tc.getTcCode(), entity.getExamName(), entity.getExamDate(),
                entity.getStartTime(), entity.getEndTime(), entity.getRoom(),
                dto.getRemark() == null || dto.getRemark().isBlank() ? "无" : dto.getRemark()));
        n.setNoticeType("EXAM");
        n.setTargetType("TC");
        n.setTcId(tc.getTcId());
        n.setPublisherId(userId);
        noticeMapper.insert(n);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long examId, ExamDTO dto) {
        if (examMapper.selectById(examId) == null) {
            throw new BizException(40401, "考试安排不存在");
        }
        ExamArrangement entity = new ExamArrangement();
        entity.setExamId(examId);
        validateAndFill(dto, examId, entity);
        examMapper.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long examId) {
        if (examMapper.selectById(examId) == null) {
            throw new BizException(40401, "考试安排不存在");
        }
        examMapper.deleteById(examId);
    }
}
