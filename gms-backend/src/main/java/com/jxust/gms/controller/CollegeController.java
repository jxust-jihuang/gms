package com.jxust.gms.controller;

import com.jxust.gms.common.result.Result;
import com.jxust.gms.entity.College;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/colleges")
@RequiredArgsConstructor
public class CollegeController {

    private final BaseDataService baseDataService;

    @GetMapping
    public Result<List<College>> list() {
        return Result.ok(baseDataService.listColleges());
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid College college) {
        baseDataService.createCollege(college);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid College college) {
        baseDataService.updateCollege(id, college);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        baseDataService.deleteCollege(id);
        return Result.ok();
    }
}
