package com.ydstadium.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ydstadium.entity.Attendance;

public interface AttendanceService extends IService<Attendance> {

    boolean checkOut(Long id);
}
