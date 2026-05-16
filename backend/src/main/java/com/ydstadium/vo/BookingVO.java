package com.ydstadium.vo;

import com.ydstadium.entity.Booking;
import lombok.Data;

@Data
public class BookingVO extends Booking {
    private String memberName;
    private String courseName;
    private String coachName;
    private String venueName;
}
