package com.ydstadium.vo;

import com.ydstadium.entity.Attendance;
import lombok.Data;

@Data
public class AttendanceVO extends Attendance {
    private String memberName;
    private String bookingInfo;
}
