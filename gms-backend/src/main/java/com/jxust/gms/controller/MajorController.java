package com.jxust.gms.controller;

import com.jxust.gms.common.result.Result;
import com.jxust.gms.entity.Major;
import com.jxust.gms.service.BaseDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/majors")
@RequiredArgsConstructor
public class MajorController {

    private final BaseDataService baseDataService;

    @GetMapping
    public Result<List<Major>> list(@RequestParam(required = false) Long collegeId) {
        return Result.ok(baseDataService.listMajors(collegeId));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid Major major) {
        baseDataService.createMajor(major);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid Major major) {
        baseDataService.updateMajor(id, major);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        baseDataService.deleteMajor(id);
        return Result.ok();
    }
}
