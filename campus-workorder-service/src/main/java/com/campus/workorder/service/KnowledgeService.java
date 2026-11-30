package com.campus.workorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.common.result.Result;
import com.campus.workorder.entity.Knowledge;
import com.campus.workorder.mapper.KnowledgeMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class KnowledgeService {

    @Resource
    private KnowledgeMapper knowledgeMapper;

    public List<Knowledge> list(String keyword) {
        LambdaQueryWrapper<Knowledge> wrapper = new LambdaQueryWrapper<Knowledge>()
                .orderByDesc(Knowledge::getCreateTime);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Knowledge::getFaultType, keyword)
                    .or().like(Knowledge::getFaultDesc, keyword)
                    .or().like(Knowledge::getSolveMethod, keyword));
        }
        return knowledgeMapper.selectList(wrapper);
    }

    public Result<String> save(Knowledge knowledge) {
        if (knowledge.getFaultDesc() == null || knowledge.getFaultDesc().isEmpty()) {
            return Result.fail("故障描述不能为空");
        }
        knowledge.setId(null);
        knowledge.setCreateTime(LocalDateTime.now());
        if (knowledge.getRefCount() == null) {
            knowledge.setRefCount(0);
        }
        knowledgeMapper.insert(knowledge);
        return Result.ok("新增成功", null);
    }

    public Result<String> update(Knowledge knowledge) {
        knowledgeMapper.updateById(knowledge);
        return Result.ok("修改成功", null);
    }

    public Result<String> delete(Long id) {
        knowledgeMapper.deleteById(id);
        return Result.ok("删除成功", null);
    }
}
