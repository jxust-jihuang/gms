package com.jxust.gms.controller;

import com.jxust.gms.common.result.Result;
import com.jxust.gms.entity.ClassInfo;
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
@RequestMapping("/api/v1/classes")
@RequiredArgsConstructor
public class ClassInfoController {

    private final BaseDataService baseDataService;

    @GetMapping
    public Result<List<ClassInfo>> list(@RequestParam(required = false) Long majorId,
                                        @RequestParam(required = false) Integer gradeYear) {
        return Result.ok(baseDataService.listClasses(majorId, gradeYear));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid ClassInfo classInfo) {
        baseDataService.createClass(classInfo);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid ClassInfo classInfo) {
        baseDataService.updateClass(id, classInfo);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        baseDataService.deleteClass(id);
        return Result.ok();
    }
}
