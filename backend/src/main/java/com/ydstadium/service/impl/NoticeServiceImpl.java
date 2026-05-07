package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Notice;
import com.ydstadium.mapper.NoticeMapper;
import com.ydstadium.service.NoticeService;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
}
