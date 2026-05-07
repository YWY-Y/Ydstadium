package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.ScoreRecord;
import com.ydstadium.mapper.ScoreRecordMapper;
import com.ydstadium.service.ScoreRecordService;
import org.springframework.stereotype.Service;

@Service
public class ScoreRecordServiceImpl extends ServiceImpl<ScoreRecordMapper, ScoreRecord> implements ScoreRecordService {
}
