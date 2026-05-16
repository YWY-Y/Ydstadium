package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Attendance;
import com.ydstadium.mapper.AttendanceMapper;
import com.ydstadium.service.AttendanceService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, Attendance> implements AttendanceService {

    @Override
    public boolean save(Attendance attendance) {
        LambdaQueryWrapper<Attendance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attendance::getBookingId, attendance.getBookingId());
        long count = count(queryWrapper);
        if (count > 0) {
            throw new IllegalArgumentException("该预约已完成签到");
        }

        attendance.setCheckInTime(LocalDateTime.now());
        return super.save(attendance);
    }

    @Override
    public boolean checkOut(Long id) {
        Attendance attendance = getById(id);
        if (attendance == null) {
            throw new IllegalArgumentException("考勤记录不存在");
        }
        if (attendance.getCheckInTime() == null) {
            throw new IllegalArgumentException("尚未签到，无法签退");
        }
        if (attendance.getCheckOutTime() != null) {
            throw new IllegalArgumentException("已签退，无需重复操作");
        }
        attendance.setCheckOutTime(LocalDateTime.now());
        return updateById(attendance);
    }
}
