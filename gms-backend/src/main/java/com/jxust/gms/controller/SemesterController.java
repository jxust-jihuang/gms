package com.jxust.gms.controller;

import com.jxust.gms.common.result.Result;
import com.jxust.gms.entity.Semester;
import com.jxust.gms.service.BaseDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/semesters")
@RequiredArgsConstructor
public class SemesterController {

    private final BaseDataService baseDataService;

    @GetMapping
    public Result<List<Semester>> list() {
        return Result.ok(baseDataService.listSemesters());
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid Semester semester) {
        baseDataService.createSemester(semester);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid Semester semester) {
        baseDataService.updateSemester(id, semester);
        return Result.ok();
    }

    @PutMapping("/{id}/current")
    public Result<Void> setCurrent(@PathVariable Long id) {
        baseDataService.setCurrentSemester(id);
        return Result.ok();
    }
}
