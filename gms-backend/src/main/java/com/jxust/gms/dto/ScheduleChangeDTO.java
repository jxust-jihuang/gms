package com.jxust.gms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScheduleChangeDTO {
    @NotNull(message = "请选择教学班")
    private Long tcId;
    private String changeType = "TIME";
    private Integer newDay;
    private Integer newStart;
    private Integer newEnd;
    private String newRoom;
    @NotBlank(message = "请填写申请理由")
    private String reason;
}
