package com.ydstadium.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ydstadium.entity.TrialBooking;

import java.time.LocalDate;

public interface TrialBookingService extends IService<TrialBooking> {

    boolean book(TrialBooking trialBooking);

    boolean cancelBooking(Long id);

    Integer checkVenueAvailable(Long venueId, LocalDate date, String timeSlot);
}
