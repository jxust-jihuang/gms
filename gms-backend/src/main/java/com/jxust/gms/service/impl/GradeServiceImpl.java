package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.GradeItemDTO;
import com.jxust.gms.dto.ReviewDTO;
import com.jxust.gms.entity.Grade;
import com.jxust.gms.entity.GradeLog;
import com.jxust.gms.entity.Student;
import com.jxust.gms.entity.TeachingClass;
import com.jxust.gms.entity.Teacher;
import com.jxust.gms.mapper.EnrollmentMapper;
import com.jxust.gms.mapper.GradeLogMapper;
import com.jxust.gms.mapper.GradeMapper;
import com.jxust.gms.mapper.StudentMapper;
import com.jxust.gms.mapper.TeacherMapper;
import com.jxust.gms.mapper.TeachingClassMapper;
import com.jxust.gms.service.GradeService;
import com.jxust.gms.vo.GpaVO;
import com.jxust.gms.vo.GradeSheetRespVO;
import com.jxust.gms.vo.GradeSheetVO;
import com.jxust.gms.vo.PendingReviewVO;
import com.jxust.gms.vo.StudentGradeVO;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GradeServiceImpl implements GradeService {

    private static final BigDecimal PASS = new BigDecimal("60");
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal FIFTY = new BigDecimal("50");
    private static final Map<String, String> STATUS_LABEL = Map.of(
            "DRAFT", "草稿", "SUBMITTED", "待审核", "APPROVED", "已通过", "REJECTED", "已驳回");

    private final GradeMapper gradeMapper;
    private final GradeLogMapper gradeLogMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;

    // ==================== 成绩单查询 ====================

    @Override
    public GradeSheetRespVO getSheet(Long tcId, Long userId, String role) {
        TeachingClass tc = teachingClassMapper.selectById(tcId);
        if (tc == null) {
            throw new BizException(40401, "教学班不存在");
        }
        if ("TEACHER".equals(role)) {
            checkOwner(tc, userId);
        }
        GradeSheetRespVO resp = new GradeSheetRespVO();
        resp.setTcId(tc.getTcId());
        resp.setTcCode(tc.getTcCode());
        resp.setCourseCode(tc.getCourseCode());
        resp.setCourseName(tc.getCourseName());
        resp.setCourseType(tc.getCourseType());
        resp.setCredit(tc.getCredit());
        resp.setSemesterId(tc.getSemesterId());
        resp.setSemesterName(tc.getSemesterName());
        resp.setTeacherName(tc.getTeacherName());
        resp.setCapacity(tc.getCapacity());
        resp.setUsualRatio(tc.getUsualRatio());
        resp.setMidtermRatio(tc.getMidtermRatio());
        resp.setFinalRatio(tc.getFinalRatio());
        resp.setSchedule(tc.getSchedule());
        resp.setTcStatus(tc.getStatus());
        resp.setEnrolledCount(tc.getEnrolledCount());
        resp.setStudents(gradeMapper.selectSheet(tcId));
        resp.setStatus(aggregateStatus(tcId, tc.getEnrolledCount() == null ? 0 : tc.getEnrolledCount()));
        if ("REJECTED".equals(resp.getStatus())) {
            resp.setReviewComment(gradeMapper.selectLatestRejectComment(tcId));
        }
        return resp;
    }

    /** 根据各状态记录数汇总整张成绩单的状态 */
    private String aggregateStatus(Long tcId, int enrolledCount) {
        int submitted = 0, approved = 0, rejected = 0, total = 0;
        for (Map<String, Object> row : gradeMapper.selectStatusCounts(tcId)) {
            String status = String.valueOf(row.get("status"));
            int cnt = ((Number) row.get("cnt")).intValue();
            total += cnt;
            switch (status) {
                case "SUBMITTED" -> submitted += cnt;
                case "APPROVED" -> approved += cnt;
                case "REJECTED" -> rejected += cnt;
                default -> { }
            }
        }
        if (submitted > 0) {
            return "SUBMITTED";
        }
        if (rejected > 0) {
            return "REJECTED";
        }
        if (total > 0 && approved == total && total >= enrolledCount) {
            return "APPROVED";
        }
        return "DRAFT";
    }

    // ==================== 成绩计算 ====================

    private void calcScore(Grade g, TeachingClass tc) {
        BigDecimal total = part(g.getUsualScore(), tc.getUsualRatio())
                .add(part(g.getMidtermScore(), tc.getMidtermRatio()))
                .add(part(g.getFinalScore(), tc.getFinalRatio()))
                .setScale(1, RoundingMode.HALF_UP);
        g.setTotalScore(total);
        g.setGradePoint(total.compareTo(PASS) < 0
                ? BigDecimal.ZERO.setScale(2)
                : total.subtract(FIFTY).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP));
    }

    private BigDecimal part(BigDecimal score, BigDecimal ratio) {
        if (ratio == null || ratio.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        if (score == null) {
            throw new BizException(40001, "存在未录入的成绩项");
        }
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(HUNDRED) > 0) {
            throw new BizException(40001, "成绩必须在 0～100 之间");
        }
        return score.multiply(ratio);
    }

    // ==================== 保存草稿 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDraft(Long tcId, List<GradeItemDTO> items, Long userId) {
        TeachingClass tc = getOwnedClass(tcId, userId);
        doSaveDraft(tc, items, userId);
    }

    private void doSaveDraft(TeachingClass tc, List<GradeItemDTO> items, Long userId) {
        if (items == null || items.isEmpty()) {
            throw new BizException(40001, "没有需要保存的成绩");
        }
        Long tcId = tc.getTcId();
        Map<Long, GradeSheetVO> beforeMap = new HashMap<>();
        for (GradeSheetVO row : gradeMapper.selectSheet(tcId)) {
            beforeMap.put(row.getStudentId(), row);
        }
        List<Long> studentIds = new ArrayList<>();
        for (GradeItemDTO item : items) {
            GradeSheetVO row = beforeMap.get(item.getStudentId());
            if (row == null) {
                throw new BizException(40001, "存在不属于本教学班在选名单的学生");
            }
            if (!studentIds.contains(item.getStudentId())) {
                studentIds.add(item.getStudentId());
            }
            checkRequired(row.getStudentNo(), "平时", item.getUsualScore(), tc.getUsualRatio());
            checkRequired(row.getStudentNo(), "期中", item.getMidtermScore(), tc.getMidtermRatio());
            checkRequired(row.getStudentNo(), "期末", item.getFinalScore(), tc.getFinalRatio());
        }
        if (gradeMapper.countLocked(tcId, studentIds) > 0) {
            throw new BizException(40901, "成绩已提交或已通过，不能修改");
        }
        List<Grade> list = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (GradeItemDTO item : items) {
            if (!seen.add(item.getStudentId())) {
                throw new BizException(40001, "存在重复的学生成绩记录");
            }
            Grade g = new Grade();
            g.setTcId(tcId);
            g.setStudentId(item.getStudentId());
            g.setUsualScore(item.getUsualScore());
            g.setMidtermScore(item.getMidtermScore());
            g.setFinalScore(item.getFinalScore());
            g.setEnteredBy(userId);
            try {
                calcScore(g, tc);
            } catch (BizException e) {
                throw new BizException(e.getCode(),
                        "学号 " + beforeMap.get(item.getStudentId()).getStudentNo() + "：" + e.getMessage());
            }
            list.add(g);
        }
        gradeMapper.insertOrUpdateBatch(list);

        Map<Long, GradeSheetVO> afterMap = new HashMap<>();
        for (GradeSheetVO row : gradeMapper.selectSheet(tcId)) {
            afterMap.put(row.getStudentId(), row);
        }
        List<GradeLog> logs = new ArrayList<>();
        for (Grade g : list) {
            GradeSheetVO before = beforeMap.get(g.getStudentId());
            GradeSheetVO after = afterMap.get(g.getStudentId());
            GradeLog log = new GradeLog();
            log.setGradeId(after.getGradeId());
            log.setAction(before.getGradeId() == null ? "CREATE" : "UPDATE");
            log.setOperatorId(userId);
            log.setBeforeValue(before.getGradeId() == null ? null : snapshot(before.getUsualScore(),
                    before.getMidtermScore(), before.getFinalScore(), before.getTotalScore()));
            log.setAfterValue(snapshot(g.getUsualScore(), g.getMidtermScore(), g.getFinalScore(), g.getTotalScore()));
            logs.add(log);
        }
        gradeLogMapper.insertBatch(logs);
    }

    private void checkRequired(String studentNo, String itemName, BigDecimal score, BigDecimal ratio) {
        if (ratio != null && ratio.compareTo(BigDecimal.ZERO) > 0 && score == null) {
            throw new BizException(40001, "学号 " + studentNo + " 的" + itemName + "成绩未录入");
        }
    }

    private String snapshot(BigDecimal usual, BigDecimal midterm, BigDecimal finalScore, BigDecimal total) {
        return "平时:" + plain(usual) + ",期中:" + plain(midterm)
                + ",期末:" + plain(finalScore) + ",总评:" + plain(total);
    }

    private String plain(BigDecimal v) {
        return v == null ? "-" : v.stripTrailingZeros().toPlainString();
    }

    // ==================== 提交与审核 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long tcId, Long userId) {
        getOwnedClass(tcId, userId);
        if (enrollmentMapper.countActive(tcId) == 0) {
            throw new BizException(40001, "教学班没有学生，无法提交");
        }
        int incomplete = gradeMapper.countIncomplete(tcId);      // 未录入或总评为空的人数
        if (incomplete > 0) {
            throw new BizException(40001, "尚有 " + incomplete + " 名学生未完成成绩录入");
        }
        int rows = gradeMapper.updateStatus(tcId, List.of("DRAFT", "REJECTED"),
                "SUBMITTED", userId, LocalDateTime.now());
        if (rows == 0) {
            throw new BizException(40901, "当前没有可提交的成绩");
        }
        gradeLogMapper.insertStatusLog(tcId, "SUBMIT", userId, null);
    }

    @Override
    public PageResult<PendingReviewVO> listPending(Long semesterId, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        long total = gradeMapper.countPendingClasses(semesterId);
        List<PendingReviewVO> records = gradeMapper.selectPendingClasses(semesterId, (page - 1) * size, size);
        return PageResult.of(total, page, size, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(Long tcId, ReviewDTO dto, Long adminId) {
        if (!"APPROVED".equals(dto.getResult()) && !"REJECTED".equals(dto.getResult())) {
            throw new BizException(40001, "审核结果不合法");
        }
        if ("REJECTED".equals(dto.getResult()) && !StringUtils.hasText(dto.getComment())) {
            throw new BizException(40001, "驳回时必须填写审核意见");
        }
        int rows = gradeMapper.review(tcId, dto.getResult(), adminId,
                dto.getComment(), LocalDateTime.now());
        if (rows == 0) {
            throw new BizException(40901, "该教学班没有待审核的成绩");
        }
        gradeLogMapper.insertReviewLog(tcId, dto.getResult(), adminId, dto.getComment());
    }

    // ==================== Excel 导入导出 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importExcel(Long tcId, MultipartFile file, Long userId) {
        TeachingClass tc = getOwnedClass(tcId, userId);
        if (file == null || file.isEmpty()) {
            throw new BizException(40001, "请选择要导入的 Excel 文件");
        }
        Map<String, GradeSheetVO> byNo = new HashMap<>();
        for (GradeSheetVO row : gradeMapper.selectSheet(tcId)) {
            byNo.put(row.getStudentNo(), row);
        }
        DataFormatter formatter = new DataFormatter();
        List<String> errors = new ArrayList<>();
        List<GradeItemDTO> items = new ArrayList<>();
        Set<String> seenNos = new HashSet<>();

        try (InputStream in = file.getInputStream(); Workbook wb = WorkbookFactory.create(in)) {
            Sheet sheet = wb.getSheetAt(0);
            Row header = sheet.getRow(0);
            if (header == null) {
                throw new BizException(40001, "模板不正确，第一行应为表头");
            }
            Map<String, Integer> colIdx = new HashMap<>();
            for (Cell cell : header) {
                colIdx.put(formatter.formatCellValue(cell).trim(), cell.getColumnIndex());
            }
            if (!colIdx.containsKey("学号")) {
                throw new BizException(40001, "模板不正确，缺少列：学号");
            }
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                int rowNo = r + 1;
                String no = text(row, colIdx.get("学号"), formatter);
                if (no.isEmpty() || no.startsWith("//")) {
                    continue;
                }
                GradeSheetVO stu = byNo.get(no);
                if (stu == null) {
                    errors.add("第 " + rowNo + " 行：学号 " + no + " 不在本教学班在选名单中");
                    continue;
                }
                if (!seenNos.add(no)) {
                    errors.add("第 " + rowNo + " 行：学号 " + no + " 重复");
                    continue;
                }
                BigDecimal usual = number(row, colIdx.get("平时"), "平时", rowNo, errors);
                BigDecimal midterm = number(row, colIdx.get("期中"), "期中", rowNo, errors);
                BigDecimal fin = number(row, colIdx.get("期末"), "期末", rowNo, errors);
                boolean rowOk = true;
                if (tc.getUsualRatio().compareTo(BigDecimal.ZERO) > 0 && usual == null) {
                    errors.add("第 " + rowNo + " 行：平时成绩为空");
                    rowOk = false;
                }
                if (tc.getMidtermRatio().compareTo(BigDecimal.ZERO) > 0 && midterm == null) {
                    errors.add("第 " + rowNo + " 行：期中成绩为空");
                    rowOk = false;
                }
                if (tc.getFinalRatio().compareTo(BigDecimal.ZERO) > 0 && fin == null) {
                    errors.add("第 " + rowNo + " 行：期末成绩为空");
                    rowOk = false;
                }
                if (!rowOk) {
                    continue;
                }
                GradeItemDTO item = new GradeItemDTO();
                item.setStudentId(stu.getStudentId());
                item.setUsualScore(usual);
                item.setMidtermScore(midterm);
                item.setFinalScore(fin);
                items.add(item);
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(40001, "无法解析 Excel 文件，请使用导出的成绩单模板填写");
        }

        if (!errors.isEmpty()) {
            List<String> show = errors.subList(0, Math.min(errors.size(), 5));
            String msg = String.join("；", show);
            if (errors.size() > 5) {
                msg += " 等共 " + errors.size() + " 处错误";
            }
            throw new BizException(40001, "导入失败：" + msg);
        }
        if (items.isEmpty()) {
            throw new BizException(40001, "文件中没有可导入的成绩");
        }
        doSaveDraft(tc, items, userId);
        return "成功导入 " + items.size() + " 条成绩";
    }

    private String text(Row row, Integer idx, DataFormatter formatter) {
        if (idx == null) {
            return "";
        }
        Cell cell = row.getCell(idx);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private BigDecimal number(Row row, Integer idx, String label, int rowNo, List<String> errors) {
        if (idx == null) {
            return null;
        }
        Cell cell = row.getCell(idx);
        if (cell == null) {
            return null;
        }
        String s = new DataFormatter().formatCellValue(cell).trim();
        if (s.isEmpty()) {
            return null;
        }
        BigDecimal v;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                v = BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);
            } else {
                v = new BigDecimal(s);
            }
        } catch (Exception e) {
            errors.add("第 " + rowNo + " 行：" + label + "成绩 " + s + " 不是有效数字");
            return null;
        }
        if (v.compareTo(BigDecimal.ZERO) < 0 || v.compareTo(HUNDRED) > 0) {
            errors.add("第 " + rowNo + " 行：" + label + "分数 " + plain(v) + " 超出范围");
            return null;
        }
        return v;
    }

    @Override
    public byte[] exportExcel(Long tcId, Long userId, String role) {
        TeachingClass tc = teachingClassMapper.selectById(tcId);
        if (tc == null) {
            throw new BizException(40401, "教学班不存在");
        }
        if ("TEACHER".equals(role)) {
            checkOwner(tc, userId);
        }
        List<GradeSheetVO> rows = gradeMapper.selectSheet(tcId);
        String[] headers = {"学号", "姓名", "班级", "平时", "期中", "期末", "总评", "绩点", "状态"};
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("成绩单");
            CellStyle headStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headStyle.setFont(font);
            Row head = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = head.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headStyle);
                sheet.setColumnWidth(i, 14 * 256);
            }
            int r = 1;
            for (GradeSheetVO g : rows) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(g.getStudentNo());
                row.createCell(1).setCellValue(g.getStudentName());
                row.createCell(2).setCellValue(g.getClassName());
                setNum(row, 3, g.getUsualScore());
                setNum(row, 4, g.getMidtermScore());
                setNum(row, 5, g.getFinalScore());
                setNum(row, 6, g.getTotalScore());
                setNum(row, 7, g.getGradePoint());
                row.createCell(8).setCellValue(STATUS_LABEL.getOrDefault(g.getStatus(), g.getStatus()));
            }
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new BizException(50000, "导出成绩单失败");
        }
    }

    private void setNum(Row row, int col, BigDecimal v) {
        if (v == null) {
            row.createCell(col).setBlank();
        } else {
            row.createCell(col).setCellValue(v.doubleValue());
        }
    }

    // ==================== 学生查询 ====================

    @Override
    public List<StudentGradeVO> listMyGrades(Long userId, Long semesterId) {
        Student student = currentStudent(userId);
        return gradeMapper.selectMyGrades(student.getStudentId(), semesterId);
    }

    @Override
    public List<Map<String, Object>> getTranscript(Long userId, Long semesterId) {
        Student student = currentStudent(userId);
        List<StudentGradeVO> grades = gradeMapper.selectMyGrades(student.getStudentId(), semesterId);
        List<GpaVO> gpas = gradeMapper.selectGpa(student.getStudentId());
        Map<Long, List<StudentGradeVO>> bySemester = new HashMap<>();
        for (StudentGradeVO g : grades) {
            bySemester.computeIfAbsent(g.getSemesterId(), k -> new ArrayList<>()).add(g);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (GpaVO gpa : gpas) {
            if (semesterId != null && !semesterId.equals(gpa.getSemesterId())) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("semesterId", gpa.getSemesterId());
            item.put("semesterName", gpa.getSemesterName());
            item.put("avgGpa", gpa.getAvgGpa());
            item.put("weightedScore", gpa.getWeightedScore());
            item.put("totalCredit", gpa.getTotalCredit());
            item.put("courses", bySemester.getOrDefault(gpa.getSemesterId(), List.of()));
            result.add(item);
        }
        return result;
    }

    @Override
    public List<GpaVO> getGpa(Long userId) {
        Student student = currentStudent(userId);
        return gradeMapper.selectGpa(student.getStudentId());
    }

    private Student currentStudent(Long userId) {
        Student student = studentMapper.selectByUserId(userId);
        if (student == null) {
            throw new BizException(40301, "当前账号未关联学生档案");
        }
        return student;
    }

    // ==================== 归属校验 ====================

    private TeachingClass getOwnedClass(Long tcId, Long userId) {
        TeachingClass tc = teachingClassMapper.selectById(tcId);
        if (tc == null) {
            throw new BizException(40401, "教学班不存在");
        }
        checkOwner(tc, userId);
        return tc;
    }

    private void checkOwner(TeachingClass tc, Long userId) {
        Teacher teacher = teacherMapper.selectByUserId(userId);
        if (teacher == null || !tc.getTeacherId().equals(teacher.getTeacherId())) {
            throw new BizException(40301, "只能操作本人任教的教学班");
        }
    }
}
