package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Booking;
import com.ydstadium.mapper.BookingMapper;
import com.ydstadium.service.BookingService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class BookingServiceImpl extends ServiceImpl<BookingMapper, Booking> implements BookingService {

    @Override
    public boolean save(Booking booking) {
        if (booking.getBookingDate() == null) {
            booking.setBookingDate(LocalDate.now());
        }
        if (booking.getStatus() == null) {
            booking.setStatus(0);
        }
        return super.save(booking);
    }

    public boolean cancelBooking(Long id) {
        Booking booking = getById(id);
        if (booking == null) {
            throw new IllegalArgumentException("预约记录不存在");
        }
        booking.setStatus(3);
        return updateById(booking);
    }
}
