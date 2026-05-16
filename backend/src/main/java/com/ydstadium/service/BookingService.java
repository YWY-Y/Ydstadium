package com.ydstadium.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ydstadium.entity.Booking;

import java.time.LocalDate;

public interface BookingService extends IService<Booking> {

    boolean book(Booking booking);

    boolean cancelBooking(Long id);

    boolean consumeHour(Long bookingId);

    boolean updateHours(Long bookingId, Integer totalHours, Integer usedHours);

    Integer checkVenueAvailable(Long venueId, LocalDate date, String timeSlot);
}
