package com.campus.workorder.controller;

import com.campus.common.result.Result;
import com.campus.workorder.entity.Knowledge;
import com.campus.workorder.service.KnowledgeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    @Resource
    private KnowledgeService knowledgeService;

    @GetMapping("/list")
    public Result<List<Knowledge>> list(@RequestParam(required = false) String keyword) {
        return Result.ok(knowledgeService.list(keyword));
    }

    @PostMapping("/save")
    public Result<String> save(@RequestBody Knowledge knowledge) {
        return knowledgeService.save(knowledge);
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody Knowledge knowledge) {
        return knowledgeService.update(knowledge);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        return knowledgeService.delete(id);
    }
}
