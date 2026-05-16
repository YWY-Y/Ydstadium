package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Booking;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.Venue;
import com.ydstadium.mapper.BookingMapper;
import com.ydstadium.mapper.CoachMapper;
import com.ydstadium.mapper.CourseMapper;
import com.ydstadium.mapper.VenueMapper;
import com.ydstadium.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class BookingServiceImpl extends ServiceImpl<BookingMapper, Booking> implements BookingService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CoachMapper coachMapper;

    @Autowired
    private VenueMapper venueMapper;

    @Override
    public boolean book(Booking booking) {
        if (booking.getBookingDate() == null) {
            booking.setBookingDate(LocalDate.now());
        }
        if (booking.getStatus() == null) {
            booking.setStatus(0);
        }

        Course course = courseMapper.selectById(booking.getCourseId());
        if (course == null) {
            throw new IllegalArgumentException("课程不存在");
        }

        Integer venueStatus = checkVenueAvailable(booking.getVenueId(), booking.getBookingDate(), booking.getTimeSlot());
        if (venueStatus == -1) {
            throw new IllegalArgumentException("场地不存在或已停用");
        }
        if (venueStatus == 0) {
            Venue venue = venueMapper.selectById(booking.getVenueId());
            long venueCount = countVenueBookings(booking.getVenueId(), booking.getBookingDate(), booking.getTimeSlot());
            throw new IllegalArgumentException("场地【" + (venue != null ? venue.getName() : "") + "】在 " + booking.getBookingDate() + " " + booking.getTimeSlot() + " 已满（" + venueCount + "/" + venue.getCapacity() + "），请更换场地");
        }

        boolean coachConflict = checkCoachConflict(course.getCoachId(), booking.getBookingDate(), booking.getTimeSlot(), null);
        if (coachConflict) {
            Coach coach = coachMapper.selectById(course.getCoachId());
            throw new IllegalArgumentException("教练【" + (coach != null ? coach.getName() : "") + "】在 " + booking.getBookingDate() + " " + booking.getTimeSlot() + " 已有其他预约或课程，预约失败");
        }

        long currentCount = countCourseBookings(booking.getCourseId(), booking.getBookingDate(), booking.getTimeSlot());
        if (currentCount >= course.getMaxStudents()) {
            throw new IllegalArgumentException("该课程人数已满（" + currentCount + "/" + course.getMaxStudents() + "），预约失败");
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

    public boolean consumeHour(Long bookingId) {
        Booking booking = getById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("预约记录不存在");
        }
        int remaining = (booking.getTotalHours() == null ? 0 : booking.getTotalHours())
                - (booking.getUsedHours() == null ? 0 : booking.getUsedHours());
        if (remaining <= 0) {
            throw new IllegalArgumentException("该课程课时已用完，无法消课");
        }
        booking.setUsedHours((booking.getUsedHours() == null ? 0 : booking.getUsedHours()) + 1);
        return updateById(booking);
    }

    public boolean updateHours(Long bookingId, Integer totalHours, Integer usedHours) {
        Booking booking = getById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("预约记录不存在");
        }
        if (totalHours != null) booking.setTotalHours(totalHours);
        if (usedHours != null) booking.setUsedHours(usedHours);
        return updateById(booking);
    }

    private long countCourseBookings(Long courseId, LocalDate date, String timeSlot) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Booking::getCourseId, courseId)
                .eq(Booking::getBookingDate, date)
                .in(Booking::getStatus, 0, 1, 2);

        List<Booking> existing = list(wrapper);
        long count = 0;
        for (Booking b : existing) {
            if (isTimeOverlap(timeSlot, b.getTimeSlot())) {
                count++;
            }
        }
        return count;
    }

    private long countVenueBookings(Long venueId, LocalDate date, String timeSlot) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Booking::getVenueId, venueId)
                .eq(Booking::getBookingDate, date)
                .in(Booking::getStatus, 0, 1, 2);

        List<Booking> existing = list(wrapper);
        long count = 0;
        for (Booking b : existing) {
            if (isTimeOverlap(timeSlot, b.getTimeSlot())) {
                count++;
            }
        }
        return count;
    }

    private boolean checkCoachConflict(Long coachId, LocalDate date, String timeSlot, Long excludeBookingId) {
        List<Course> coachCourses = courseMapper.selectList(
                new LambdaQueryWrapper<Course>().eq(Course::getCoachId, coachId)
        );

        if (coachCourses.isEmpty()) {
            return false;
        }

        List<Long> courseIds = coachCourses.stream().map(Course::getId).collect(java.util.stream.Collectors.toList());

        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Booking::getCourseId, courseIds)
                .eq(Booking::getBookingDate, date)
                .in(Booking::getStatus, 0, 1, 2);
        if (excludeBookingId != null) {
            wrapper.ne(Booking::getId, excludeBookingId);
        }

        List<Booking> existingBookings = list(wrapper);

        for (Booking existing : existingBookings) {
            if (isTimeOverlap(timeSlot, existing.getTimeSlot())) {
                return true;
            }
        }

        return false;
    }

    public Integer checkVenueAvailable(Long venueId) {
        Venue venue = venueMapper.selectById(venueId);
        if (venue == null || venue.getStatus() == 0) {
            return -1;
        }
        return 1;
    }

    public Integer checkVenueAvailable(Long venueId, LocalDate date, String timeSlot) {
        Venue venue = venueMapper.selectById(venueId);
        if (venue == null || venue.getStatus() == 0) {
            return -1;
        }

        long count = countVenueBookings(venueId, date, timeSlot);
        if (count >= venue.getCapacity()) {
            return 0;
        }
        return 1;
    }

    private boolean isTimeOverlap(String slot1, String slot2) {
        try {
            String[] parts1 = slot1.split("-");
            String[] parts2 = slot2.split("-");

            if (parts1.length != 2 || parts2.length != 2) {
                return false;
            }

            LocalTime start1 = LocalTime.parse(parts1[0].trim(), DateTimeFormatter.ofPattern("H:mm"));
            LocalTime end1 = LocalTime.parse(parts1[1].trim(), DateTimeFormatter.ofPattern("H:mm"));
            LocalTime start2 = LocalTime.parse(parts2[0].trim(), DateTimeFormatter.ofPattern("H:mm"));
            LocalTime end2 = LocalTime.parse(parts2[1].trim(), DateTimeFormatter.ofPattern("H:mm"));

            return start1.isBefore(end2) && start2.isBefore(end1);
        } catch (Exception e) {
            return false;
        }
    }
}
