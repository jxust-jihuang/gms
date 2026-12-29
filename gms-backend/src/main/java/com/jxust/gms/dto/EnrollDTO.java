package com.jxust.gms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EnrollDTO {
    @NotNull(message = "教学班不能为空")
    private Long tcId;
}
