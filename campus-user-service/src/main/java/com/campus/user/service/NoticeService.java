package com.campus.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.user.entity.Notice;
import com.campus.user.mapper.NoticeMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {

    @Resource
    private NoticeMapper noticeMapper;

    public void send(Long userId, String title, String content) {
        Notice notice = new Notice();
        notice.setUserId(userId);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setIsRead(0);
        notice.setCreateTime(LocalDateTime.now());
        noticeMapper.insert(notice);
    }

    public List<Notice> list(Long userId) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<Notice>()
                .orderByDesc(Notice::getCreateTime);
        if (userId != null) {
            wrapper.eq(Notice::getUserId, userId);
        }
        return noticeMapper.selectList(wrapper);
    }

    public void readAll(Long userId) {
        List<Notice> list = list(userId);
        list.forEach(n -> n.setIsRead(1));
        list.forEach(noticeMapper::updateById);
    }
}
