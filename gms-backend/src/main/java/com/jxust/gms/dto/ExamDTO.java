package com.jxust.gms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExamDTO {
    @NotNull(message = "请选择教学班")
    private Long tcId;
    @NotBlank(message = "考试名称不能为空")
    private String examName;
    @NotBlank(message = "考试日期不能为空")
    private String examDate;
    @NotBlank(message = "开始时间不能为空")
    private String startTime;
    @NotBlank(message = "结束时间不能为空")
    private String endTime;
    @NotBlank(message = "考试地点不能为空")
    private String room;
    private String remark;
}
