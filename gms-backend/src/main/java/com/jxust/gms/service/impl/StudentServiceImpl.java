package com.jxust.gms.service.impl;

import com.jxust.gms.common.exception.BizException;
import com.jxust.gms.common.result.PageResult;
import com.jxust.gms.dto.StudentSaveDTO;
import com.jxust.gms.entity.ClassInfo;
import com.jxust.gms.entity.Student;
import com.jxust.gms.entity.SysUser;
import com.jxust.gms.mapper.ClassInfoMapper;
import com.jxust.gms.mapper.EnrollmentMapper;
import com.jxust.gms.mapper.StudentMapper;
import com.jxust.gms.mapper.UserMapper;
import com.jxust.gms.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final ClassInfoMapper classInfoMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${gms.init-password}")
    private String initPassword;

    @Override
    public PageResult<Student> page(Long classId, String keyword, int page, int size) {
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        long total = studentMapper.countPage(classId, keyword);
        List<Student> records = studentMapper.selectPage(classId, keyword, (page - 1) * size, size);
        return PageResult.of(total, page, size, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(StudentSaveDTO dto) {
        if (studentMapper.existsByNo(dto.getStudentNo()) > 0) {
            throw new BizException(40901, "学号已存在");
        }
        ClassInfo classInfo = classInfoMapper.selectById(dto.getClassId());
        if (classInfo == null) {
            throw new BizException(40401, "班级不存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getStudentNo());
        user.setRealName(dto.getRealName());
        user.setRole("STUDENT");
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(1);
        user.setPassword(passwordEncoder.encode(initPassword));
        userMapper.insert(user);                       // 主键回填到 user.userId

        Student student = new Student();
        BeanUtils.copyProperties(dto, student);
        student.setUserId(user.getUserId());
        student.setEnrollmentYear(dto.getEnrollmentYear() == null
                ? classInfo.getGradeYear() : dto.getEnrollmentYear());
        student.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        studentMapper.insert(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, StudentSaveDTO dto) {
        Student exist = studentMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "学生不存在");
        }
        if (classInfoMapper.selectById(dto.getClassId()) == null) {
            throw new BizException(40401, "班级不存在");
        }
        SysUser user = new SysUser();
        user.setUserId(exist.getUserId());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        userMapper.update(user);

        exist.setClassId(dto.getClassId());
        exist.setGender(dto.getGender());
        exist.setBirthDate(dto.getBirthDate());
        exist.setEnrollmentYear(dto.getEnrollmentYear());
        exist.setStatus(dto.getStatus() == null ? exist.getStatus() : dto.getStatus());
        studentMapper.update(exist);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Student exist = studentMapper.selectById(id);
        if (exist == null) {
            throw new BizException(40401, "学生不存在");
        }
        if (studentMapper.countGrades(id) > 0) {
            throw new BizException(40901, "该学生已有成绩记录，不能删除");
        }
        if (enrollmentMapper.countByStudentId(id) > 0) {
            throw new BizException(40901, "该学生存在选课记录，不能删除");
        }
        studentMapper.deleteById(id);
        userMapper.deleteById(exist.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(40001, "请选择要导入的 Excel 文件");
        }
        List<ClassInfo> classes = classInfoMapper.selectList(null, null);
        Map<String, ClassInfo> classMap = new HashMap<>();
        for (ClassInfo c : classes) {
            classMap.put(c.getClassCode(), c);
        }
        List<String> errors = new ArrayList<>();
        List<StudentSaveDTO> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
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
            for (String required : List.of("学号", "姓名", "班级代码")) {
                if (!colIdx.containsKey(required)) {
                    throw new BizException(40001, "模板不正确，缺少列：" + required);
                }
            }
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                String no = value(row, colIdx.get("学号"), formatter);
                String name = value(row, colIdx.get("姓名"), formatter);
                String gender = colIdx.containsKey("性别") ? value(row, colIdx.get("性别"), formatter) : "";
                String classCode = value(row, colIdx.get("班级代码"), formatter);
                String yearStr = colIdx.containsKey("入学年份") ? value(row, colIdx.get("入学年份"), formatter) : "";
                if (no.isEmpty() && name.isEmpty() && classCode.isEmpty()) {
                    continue;
                }
                int rowNo = r + 1;
                if (!no.matches("\\d{10}")) {
                    errors.add("第 " + rowNo + " 行：学号必须为 10 位数字");
                    continue;
                }
                if (name.isEmpty()) {
                    errors.add("第 " + rowNo + " 行：姓名不能为空");
                    continue;
                }
                ClassInfo clazz = classMap.get(classCode);
                if (clazz == null) {
                    errors.add("第 " + rowNo + " 行：班级代码 " + classCode + " 不存在");
                    continue;
                }
                if (!gender.isEmpty() && !"男".equals(gender) && !"女".equals(gender)) {
                    errors.add("第 " + rowNo + " 行：性别只能填写男或女");
                    continue;
                }
                if (!seenNos.add(no) || studentMapper.existsByNo(no) > 0) {
                    errors.add("第 " + rowNo + " 行：学号 " + no + " 已存在");
                    continue;
                }
                Integer enrollmentYear = clazz.getGradeYear();
                if (!yearStr.isEmpty()) {
                    try {
                        enrollmentYear = Integer.parseInt(yearStr.replace(".0", ""));
                    } catch (NumberFormatException e) {
                        errors.add("第 " + rowNo + " 行：入学年份格式不正确");
                        continue;
                    }
                }
                StudentSaveDTO dto = new StudentSaveDTO();
                dto.setStudentNo(no);
                dto.setRealName(name);
                dto.setGender(gender.isEmpty() ? null : gender);
                dto.setClassId(clazz.getClassId());
                dto.setEnrollmentYear(enrollmentYear);
                rows.add(dto);
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(40001, "无法解析 Excel 文件，请使用模板填写后重新上传");
        }

        if (!errors.isEmpty()) {
            List<String> show = errors.subList(0, Math.min(errors.size(), 5));
            String msg = String.join("；", show);
            if (errors.size() > 5) {
                msg += " 等共 " + errors.size() + " 处错误";
            }
            throw new BizException(40001, "导入失败：" + msg);
        }
        if (rows.isEmpty()) {
            throw new BizException(40001, "文件中没有可导入的学生数据");
        }
        for (StudentSaveDTO dto : rows) {
            SysUser user = new SysUser();
            user.setUsername(dto.getStudentNo());
            user.setRealName(dto.getRealName());
            user.setRole("STUDENT");
            user.setStatus(1);
            user.setPassword(passwordEncoder.encode(initPassword));
            userMapper.insert(user);

            Student student = new Student();
            student.setStudentNo(dto.getStudentNo());
            student.setUserId(user.getUserId());
            student.setClassId(dto.getClassId());
            student.setGender(dto.getGender());
            student.setEnrollmentYear(dto.getEnrollmentYear());
            student.setStatus(1);
            studentMapper.insert(student);
        }
        return "成功导入 " + rows.size() + " 名学生，初始密码为 " + initPassword;
    }

    private String value(Row row, Integer idx, DataFormatter formatter) {
        if (idx == null) {
            return "";
        }
        Cell cell = row.getCell(idx);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }
}
