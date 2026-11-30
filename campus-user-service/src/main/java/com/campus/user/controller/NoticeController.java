package com.campus.user.controller;

import com.campus.common.result.Result;
import com.campus.user.entity.Notice;
import com.campus.user.service.NoticeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    private NoticeService noticeService;

    /** 查询通知（工单服务完成派单、完工后调用 /notice/send 写入） */
    @GetMapping("/list")
    public Result<List<Notice>> list(@RequestParam(required = false) Long userId) {
        return Result.ok(noticeService.list(userId));
    }

    @PostMapping("/send")
    public Result<String> send(@RequestParam Long userId,
                               @RequestParam String title,
                               @RequestParam String content) {
        noticeService.send(userId, title, content);
        return Result.ok("通知已发送", null);
    }

    @PutMapping("/readAll")
    public Result<String> readAll(@RequestParam Long userId) {
        noticeService.readAll(userId);
        return Result.ok("已全部标记为已读", null);
    }
}
