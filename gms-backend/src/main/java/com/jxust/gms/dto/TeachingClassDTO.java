package com.jxust.gms.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TeachingClassDTO {
    private Long tcId;
    @NotNull(message = "课程不能为空")
    private Long courseId;
    @NotNull(message = "学期不能为空")
    private Long semesterId;
    @NotNull(message = "任课教师不能为空")
    private Long teacherId;
    private Integer capacity;
    @NotNull(message = "平时比例不能为空")
    @DecimalMin(value = "0", message = "比例不能小于 0")
    @DecimalMax(value = "1", message = "比例不能大于 1")
    private BigDecimal usualRatio;
    @NotNull(message = "期中比例不能为空")
    @DecimalMin(value = "0", message = "比例不能小于 0")
    @DecimalMax(value = "1", message = "比例不能大于 1")
    private BigDecimal midtermRatio;
    @NotNull(message = "期末比例不能为空")
    @DecimalMin(value = "0", message = "比例不能小于 0")
    @DecimalMax(value = "1", message = "比例不能大于 1")
    private BigDecimal finalRatio;
    private String schedule;
    private Integer dayOfWeek;
    private Integer startPeriod;
    private Integer endPeriod;
    private String room;
    private Integer status;

    public com.jxust.gms.entity.TeachingClass toEntity() {
        com.jxust.gms.entity.TeachingClass tc = new com.jxust.gms.entity.TeachingClass();
        tc.setTcId(tcId);
        tc.setCourseId(courseId);
        tc.setSemesterId(semesterId);
        tc.setTeacherId(teacherId);
        tc.setCapacity(capacity);
        tc.setUsualRatio(usualRatio);
        tc.setMidtermRatio(midtermRatio);
        tc.setFinalRatio(finalRatio);
        tc.setSchedule(schedule);
        tc.setDayOfWeek(dayOfWeek);
        tc.setStartPeriod(startPeriod);
        tc.setEndPeriod(endPeriod);
        tc.setRoom(room);
        tc.setStatus(status);
        return tc;
    }
}
