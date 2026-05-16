package com.ydstadium.vo;

import com.ydstadium.entity.TrialBooking;
import lombok.Data;

@Data
public class TrialBookingVO extends TrialBooking {
    private String courseName;
    private String coachName;
    private String venueName;
}
