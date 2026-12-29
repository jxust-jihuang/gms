-- 大学成绩管理系统 v2 教务业务增量升级脚本（保留原有 12 张表数据，在旧库上仅需执行一次）
-- 新增内容：教学班结构化排课字段、调课申请、考试安排、校内通知及已读记录 4 张新表 + 配套演示数据
USE gms;
SET NAMES utf8mb4;

ALTER TABLE teaching_class
  ADD COLUMN day_of_week TINYINT DEFAULT NULL COMMENT '星期几 1~7' AFTER schedule,
  ADD COLUMN start_period TINYINT DEFAULT NULL COMMENT '开始节次 1~12' AFTER day_of_week,
  ADD COLUMN end_period TINYINT DEFAULT NULL COMMENT '结束节次 1~12' AFTER start_period,
  ADD COLUMN room VARCHAR(32) DEFAULT NULL COMMENT '上课教室' AFTER end_period,
  MODIFY COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT '1进行中 2已结课 3已停课';

UPDATE teaching_class SET
  day_of_week = CASE SUBSTRING_INDEX(schedule, ' ', 1) WHEN '周一' THEN 1 WHEN '周二' THEN 2 WHEN '周三' THEN 3 WHEN '周四' THEN 4 WHEN '周五' THEN 5 WHEN '周六' THEN 6 WHEN '周日' THEN 7 END,
  start_period = CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(schedule, ' ', 2), ' ', -1), '-', 1) AS UNSIGNED),
  end_period = CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING_INDEX(schedule, ' ', 2), ' ', -1), '-', -1), '节', 1) AS UNSIGNED),
  room = SUBSTRING_INDEX(schedule, ' ', -1)
WHERE schedule LIKE '周_% %节 %';

-- 13. 调课申请表
CREATE TABLE IF NOT EXISTS schedule_change (
  change_id      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  change_no      VARCHAR(32) NOT NULL COMMENT '申请单号',
  tc_id          BIGINT      NOT NULL COMMENT '教学班ID',
  applicant_id   BIGINT      NOT NULL COMMENT '申请教师账号ID',
  change_type    VARCHAR(16) NOT NULL DEFAULT 'TIME' COMMENT 'TIME调课(时间/教室) STOP停课',
  old_day        TINYINT     DEFAULT NULL,
  old_start      TINYINT     DEFAULT NULL,
  old_end        TINYINT     DEFAULT NULL,
  old_room       VARCHAR(32) DEFAULT NULL,
  new_day        TINYINT     DEFAULT NULL,
  new_start      TINYINT     DEFAULT NULL,
  new_end        TINYINT     DEFAULT NULL,
  new_room       VARCHAR(32) DEFAULT NULL,
  reason         VARCHAR(255) NOT NULL COMMENT '申请理由',
  status         VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED/CANCELLED',
  reviewer_id    BIGINT      DEFAULT NULL,
  reviewed_at    DATETIME    DEFAULT NULL,
  review_comment VARCHAR(255) DEFAULT NULL,
  created_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (change_id),
  UNIQUE KEY uk_change_no (change_no),
  KEY idx_change_tc (tc_id),
  KEY idx_change_status (status),
  CONSTRAINT fk_sc_tc FOREIGN KEY (tc_id) REFERENCES teaching_class (tc_id),
  CONSTRAINT fk_sc_app FOREIGN KEY (applicant_id) REFERENCES sys_user (user_id),
  CONSTRAINT fk_sc_rev FOREIGN KEY (reviewer_id) REFERENCES sys_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调课申请表';

-- 14. 考试安排表
CREATE TABLE IF NOT EXISTS exam_arrangement (
  exam_id     BIGINT      NOT NULL AUTO_INCREMENT COMMENT '考试安排ID',
  semester_id BIGINT      NOT NULL COMMENT '学期ID',
  tc_id       BIGINT      NOT NULL COMMENT '教学班ID',
  exam_name   VARCHAR(64) NOT NULL COMMENT '考试名称（如期末考试）',
  exam_date   DATE        NOT NULL COMMENT '考试日期',
  start_time  VARCHAR(8)  NOT NULL COMMENT '开始时间 HH:mm',
  end_time    VARCHAR(8)  NOT NULL COMMENT '结束时间 HH:mm',
  room        VARCHAR(32) NOT NULL COMMENT '考场教室',
  remark      VARCHAR(128) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (exam_id),
  KEY idx_exam_sem (semester_id),
  KEY idx_exam_tc (tc_id),
  KEY idx_exam_date (exam_date),
  CONSTRAINT fk_exam_sem FOREIGN KEY (semester_id) REFERENCES semester (semester_id),
  CONSTRAINT fk_exam_tc FOREIGN KEY (tc_id) REFERENCES teaching_class (tc_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试安排表';

-- 15. 校内通知表
CREATE TABLE IF NOT EXISTS notice (
  notice_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  title       VARCHAR(120) NOT NULL COMMENT '标题',
  content     TEXT         NOT NULL COMMENT '正文内容',
  notice_type VARCHAR(16)  NOT NULL DEFAULT 'NOTICE' COMMENT 'NOTICE公告 SCHEDULE调课 EXAM考试',
  target_type VARCHAR(16)  NOT NULL DEFAULT 'ALL' COMMENT 'ALL全校 ROLE指定角色 TC指定教学班',
  target_role VARCHAR(16)  DEFAULT NULL COMMENT '目标角色 TEACHER/STUDENT/ADMIN',
  tc_id       BIGINT       DEFAULT NULL COMMENT '目标教学班（target_type=TC时）',
  publisher_id BIGINT      DEFAULT NULL COMMENT '发布人账号ID',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (notice_id),
  KEY idx_notice_type (notice_type),
  KEY idx_notice_tc (tc_id),
  CONSTRAINT fk_notice_pub FOREIGN KEY (publisher_id) REFERENCES sys_user (user_id),
  CONSTRAINT fk_notice_tc FOREIGN KEY (tc_id) REFERENCES teaching_class (tc_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校内通知表';

-- 16. 通知已读记录表
CREATE TABLE IF NOT EXISTS notice_read (
  notice_id BIGINT   NOT NULL COMMENT '通知ID',
  user_id   BIGINT   NOT NULL COMMENT '用户账号ID',
  read_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (notice_id, user_id),
  CONSTRAINT fk_nr_notice FOREIGN KEY (notice_id) REFERENCES notice (notice_id),
  CONSTRAINT fk_nr_user FOREIGN KEY (user_id) REFERENCES sys_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知已读记录表';



-- 预置已通过调课的班级同步更新排课（与全新初始化保持一致）
UPDATE teaching_class SET day_of_week=2, start_period=5, end_period=6, room='教1-101', schedule='周二 5-6节 教1-101' WHERE tc_id=41;
UPDATE teaching_class SET day_of_week=1, start_period=7, end_period=8, room='教1-101', schedule='周一 7-8节 教1-101' WHERE tc_id=46;

-- 其余教学班若存在同教师/教室历史重叠不影响已有查询，可后续通过编辑教学班微调
INSERT INTO schedule_change (change_id, change_no, tc_id, applicant_id, change_type, old_day, old_start, old_end, old_room, new_day, new_start, new_end, new_room, reason, status, reviewer_id, reviewed_at, review_comment, created_at) VALUES
(1, 'SG2026120001', 41, 2, 'TIME', 3, 1, 2, '教1-105', 2, 5, 6, '教1-101', '任课教师参加省级教学研讨会，申请调整本周后续上课时间', 'APPROVED', 1, '2026-12-21 14:30:00', '同意调整，系统已同步更新教学班课表并通知选课学生', '2026-12-21 09:15:00'),
(2, 'SG2026120002', 46, 7, 'TIME', 2, 7, 8, '教3-102', 1, 7, 8, '教1-101', '教室多媒体设备故障报修，申请更换教室', 'APPROVED', 1, '2026-12-18 16:00:00', '同意，已协调调换教室', '2026-12-18 10:00:00'),
(3, 'SG2026120003', 42, 2, 'TIME', 4, 1, 2, '教3-102', 4, 7, 8, '教1-101', '周四下午学院安排集体教研活动，申请调到周五上午', 'PENDING', NULL, NULL, NULL, '2026-12-27 15:00:00'),
(4, 'SG2026120004', 44, 3, 'TIME', 1, 7, 8, '教1-105', 2, 3, 4, '教1-101', '教师出差参加学术会议，申请调整授课时段', 'PENDING', NULL, NULL, NULL, '2026-12-27 17:00:00'),
(5, 'SG2026120005', 45, 3, 'TIME', 3, 1, 2, '教1-102', 5, 5, 6, '教1-101', '原教室投影仪损坏维修中，申请更换至空闲多媒体教室', 'PENDING', NULL, NULL, NULL, '2026-12-27 18:00:00'),
(6, 'SG2026120006', 47, 24, 'TIME', 5, 1, 2, '教3-201', 3, 7, 8, '教1-101', '申请调换至上午时段以便学生听课', 'REJECTED', 1, '2026-12-23 10:00:00', '临近期末，该时段原安排较稳定，请维持原上课时间', '2026-12-22 09:00:00'),
(7, 'SG2026120007', 48, 25, 'TIME', 2, 7, 8, '教1-202', 4, 3, 4, '教1-101', '申请更换教室至一楼便于设备搬运', 'REJECTED', 1, '2026-12-19 15:00:00', '目标时段与学院公共机房排课冲突，请另选时段', '2026-12-19 11:00:00'),
(8, 'SG2026120008', 49, 10, 'TIME', 3, 3, 4, '教3-104', 4, 7, 8, '教1-101', '个人行程冲突，后行程取消', 'CANCELLED', NULL, NULL, NULL, '2026-12-17 08:30:00');

INSERT INTO exam_arrangement (exam_id, semester_id, tc_id, exam_name, exam_date, start_time, end_time, room, remark) VALUES
(1, 3, 41, '期末考试', '2027-01-04', '09:00', '11:00', '教1-101', '随堂机试/笔试结合，请提前到场'),
(2, 3, 42, '期末考试', '2027-01-04', '14:00', '16:00', '教1-101', '闭卷考试'),
(3, 3, 43, '期末考试', '2027-01-04', '19:00', '21:00', '教1-101', '闭卷考试'),
(4, 3, 44, '期末考试', '2027-01-05', '09:00', '11:00', '教1-101', '随堂机试/笔试结合，请提前到场'),
(5, 3, 45, '期末考试', '2027-01-05', '14:00', '16:00', '教1-101', '闭卷考试'),
(6, 3, 46, '期末考试', '2027-01-05', '19:00', '21:00', '教1-101', '闭卷考试'),
(7, 3, 47, '期末考试', '2027-01-06', '09:00', '11:00', '教1-101', '随堂机试/笔试结合，请提前到场'),
(8, 3, 48, '期末考试', '2027-01-06', '14:00', '16:00', '教1-101', '闭卷考试'),
(9, 3, 49, '期末考试', '2027-01-06', '19:00', '21:00', '教1-101', '闭卷考试'),
(10, 3, 50, '期末考试', '2027-01-07', '09:00', '11:00', '教1-101', '随堂机试/笔试结合，请提前到场'),
(11, 3, 51, '期末考试', '2027-01-07', '14:00', '16:00', '教1-101', '闭卷考试'),
(12, 3, 52, '期末考试', '2027-01-04', '19:00', '21:00', '教1-102', '闭卷考试'),
(13, 3, 53, '期末考试', '2027-01-07', '19:00', '21:00', '教1-101', '随堂机试/笔试结合，请提前到场'),
(14, 3, 54, '期末考试', '2027-01-08', '09:00', '11:00', '教1-101', '闭卷考试'),
(15, 3, 55, '期末考试', '2027-01-06', '09:00', '11:00', '教1-102', '闭卷考试'),
(16, 3, 56, '期末考试', '2027-01-08', '14:00', '16:00', '教1-101', '随堂机试/笔试结合，请提前到场'),
(17, 3, 57, '期末考试', '2027-01-08', '09:00', '11:00', '教1-102', '闭卷考试'),
(18, 3, 58, '期末考试', '2027-01-08', '19:00', '21:00', '教1-101', '闭卷考试'),
(19, 3, 59, '期末考试', '2027-01-11', '09:00', '11:00', '教1-101', '随堂机试/笔试结合，请提前到场'),
(20, 3, 60, '期末考试', '2027-01-11', '14:00', '16:00', '教1-101', '闭卷考试');

INSERT INTO notice (notice_id, title, content, notice_type, target_type, target_role, tc_id, publisher_id, created_at) VALUES
(1, '关于做好 2026-2027 学年第一学期期末考试工作的通知', '各教学单位：
本学期期末考试将于 2027 年 1 月 4 日至 1 月 15 日集中进行。请全体任课教师认真核对个人考试安排，提前备好试卷与考场资料；请各位同学按考试安排查询结果确认考试时间与考场地点，携带学生证或身份证提前 15 分钟入场。', 'NOTICE', 'ALL', NULL, NULL, 1, '2026-12-28 09:00:00'),
(2, '关于课程调课审核流程调整的通知', '为规范教学秩序，自本周起任课教师调课、调整教室或申请停课统一通过【调课申请】线上提交。审核通过后系统将自动更新教学班课表，并向该教学班全体选课学生推送调课通知。已结课或成绩已审核通过的教学班不再受理调课。', 'NOTICE', 'ALL', NULL, NULL, 1, '2026-12-26 10:30:00'),
(3, '教师成绩录入与提交审核工作提醒', '各位老师：本学期课程成绩提交已进入集中审核阶段。请尚未提交成绩的任课教师尽快在【成绩录入】中核对平时、期中、期末成绩比例与总评成绩并点击提交；已驳回的成绩请按审核意见修改后重新提交。', 'NOTICE', 'ROLE', 'TEACHER', NULL, 1, '2026-12-25 15:00:00'),
(4, '学生网上选课与退选注意事项', '请各位同学注意：选课前请先在【我的课表】中查看个人上课时间，避免选入与已选课程时间冲突的教学班；成绩已提交审核或已停课的教学班不可退选或改选。如有疑问请联系所在学院教学秘书。', 'NOTICE', 'ROLE', 'STUDENT', NULL, 1, '2026-12-24 11:00:00'),
(5, '考试通知：《线性代数与概率统计》期末考试', '各位同学：《线性代数与概率统计》（教学班 2026-2027-1-AI103-01）期末考试安排如下：
考试时间：2027-01-04 09:00-11:00
考试地点：教1-101
备注：随堂机试/笔试结合，请提前到场
请携带学生证/身份证提前 15 分钟到达考场。', 'EXAM', 'TC', NULL, 41, 1, '2026-12-28 14:00:00'),
(6, '考试通知：《程序设计基础》期末考试', '各位同学：《程序设计基础》（教学班 2026-2027-1-SE101-01）期末考试安排如下：
考试时间：2027-01-04 14:00-16:00
考试地点：教1-101
备注：闭卷考试
请携带学生证/身份证提前 15 分钟到达考场。', 'EXAM', 'TC', NULL, 42, 1, '2026-12-28 14:00:00'),
(7, '调课通知：《线性代数与概率统计》时间地点调整', '各位同学：《线性代数与概率统计》（教学班 2026-2027-1-AI103-01）已由教务处批准调课申请。
原安排：周三 1-2节 教1-105
调整后：周二 5-6节 教1-101
申请理由：任课教师参加省级教学研讨会，申请调整本周后续上课时间
请相互转告，按最新安排到课。', 'SCHEDULE', 'TC', NULL, 41, 1, '2026-12-21 14:30:00'),
(8, '调课通知：《运筹学》时间地点调整', '各位同学：《运筹学》（教学班 2026-2027-1-IM104-01）已由教务处批准调课申请。
原安排：周二 7-8节 教3-102
调整后：周一 7-8节 教1-101
申请理由：教室多媒体设备故障报修，申请更换教室
请相互转告，按最新安排到课。', 'SCHEDULE', 'TC', NULL, 46, 1, '2026-12-18 16:00:00');

INSERT INTO notice_read (notice_id, user_id, read_at) VALUES
(1, 1, '2026-12-28 12:00:00'),
(4, 26, '2026-12-24 14:00:00');
