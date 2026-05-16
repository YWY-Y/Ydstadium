package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Booking;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.Member;
import com.ydstadium.entity.TrialBooking;
import com.ydstadium.entity.Venue;
import com.ydstadium.mapper.BookingMapper;
import com.ydstadium.mapper.CoachMapper;
import com.ydstadium.mapper.CourseMapper;
import com.ydstadium.mapper.MemberMapper;
import com.ydstadium.mapper.TrialBookingMapper;
import com.ydstadium.mapper.VenueMapper;
import com.ydstadium.service.TrialBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class TrialBookingServiceImpl extends ServiceImpl<TrialBookingMapper, TrialBooking> implements TrialBookingService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CoachMapper coachMapper;

    @Autowired
    private VenueMapper venueMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private BookingMapper bookingMapper;

    @Override
    public boolean book(TrialBooking trialBooking) {
        if (trialBooking.getBookingDate() == null) {
            trialBooking.setBookingDate(LocalDate.now());
        }
        if (trialBooking.getStatus() == null) {
            trialBooking.setStatus(0);
        }

        Course course = courseMapper.selectById(trialBooking.getCourseId());
        if (course == null) {
            throw new IllegalArgumentException("课程不存在");
        }

        Integer venueStatus = checkVenueAvailable(trialBooking.getVenueId(), trialBooking.getBookingDate(), trialBooking.getTimeSlot());
        if (venueStatus == -1) {
            throw new IllegalArgumentException("场地不存在或已停用");
        }
        if (venueStatus == 0) {
            throw new IllegalArgumentException("该场地在 " + trialBooking.getBookingDate() + " " + trialBooking.getTimeSlot() + " 已被占用，请更换场地");
        }

        boolean coachConflict = checkCoachConflict(course.getCoachId(), trialBooking.getBookingDate(), trialBooking.getTimeSlot(), null);
        if (coachConflict) {
            Coach coach = coachMapper.selectById(course.getCoachId());
            throw new IllegalArgumentException("教练【" + (coach != null ? coach.getName() : "") + "】在 " + trialBooking.getBookingDate() + " " + trialBooking.getTimeSlot() + " 已有其他预约或课程，预约失败");
        }

        super.save(trialBooking);

        Member member = memberMapper.selectOne(
                new LambdaQueryWrapper<Member>().eq(Member::getPhone, trialBooking.getPhone())
        );
        if (member == null) {
            member = new Member();
            member.setName(trialBooking.getName());
            member.setPhone(trialBooking.getPhone());
            member.setPassword("123456");
            member.setRole("user");
            memberMapper.insert(member);
        }

        Booking booking = new Booking();
        booking.setMemberId(member.getId());
        booking.setCourseId(trialBooking.getCourseId());
        booking.setVenueId(trialBooking.getVenueId());
        booking.setBookingDate(trialBooking.getBookingDate());
        booking.setTimeSlot(trialBooking.getTimeSlot());
        booking.setStatus(0);
        booking.setRemark("免费体验课 - " + trialBooking.getName());
        bookingMapper.insert(booking);

        return true;
    }

    public boolean cancelBooking(Long id) {
        TrialBooking trialBooking = getById(id);
        if (trialBooking == null) {
            throw new IllegalArgumentException("体验课预约记录不存在");
        }
        trialBooking.setStatus(3);
        return updateById(trialBooking);
    }

    private boolean checkCoachConflict(Long coachId, LocalDate date, String timeSlot, Long excludeId) {
        List<Course> coachCourses = courseMapper.selectList(
                new LambdaQueryWrapper<Course>().eq(Course::getCoachId, coachId)
        );
        if (coachCourses.isEmpty()) return false;

        List<Long> courseIds = coachCourses.stream().map(Course::getId).collect(java.util.stream.Collectors.toList());

        LambdaQueryWrapper<TrialBooking> trialWrapper = new LambdaQueryWrapper<>();
        trialWrapper.in(TrialBooking::getCourseId, courseIds)
                .eq(TrialBooking::getBookingDate, date)
                .in(TrialBooking::getStatus, 0, 1, 2);
        if (excludeId != null) {
            trialWrapper.ne(TrialBooking::getId, excludeId);
        }
        List<TrialBooking> trialExisting = list(trialWrapper);
        for (TrialBooking tb : trialExisting) {
            if (isTimeOverlap(timeSlot, tb.getTimeSlot())) return true;
        }

        LambdaQueryWrapper<Booking> bookingWrapper = new LambdaQueryWrapper<>();
        bookingWrapper.in(Booking::getCourseId, courseIds)
                .eq(Booking::getBookingDate, date)
                .in(Booking::getStatus, 0, 1, 2);
        List<Booking> bookingExisting = bookingMapper.selectList(bookingWrapper);
        for (Booking b : bookingExisting) {
            if (isTimeOverlap(timeSlot, b.getTimeSlot())) return true;
        }

        return false;
    }

    public Integer checkVenueAvailable(Long venueId, LocalDate date, String timeSlot) {
        Venue venue = venueMapper.selectById(venueId);
        if (venue == null || venue.getStatus() == 0) return -1;

        LambdaQueryWrapper<TrialBooking> trialWrapper = new LambdaQueryWrapper<>();
        trialWrapper.eq(TrialBooking::getVenueId, venueId)
                .eq(TrialBooking::getBookingDate, date)
                .in(TrialBooking::getStatus, 0, 1, 2);
        List<TrialBooking> trialExisting = list(trialWrapper);
        for (TrialBooking tb : trialExisting) {
            if (isTimeOverlap(timeSlot, tb.getTimeSlot())) return 0;
        }

        LambdaQueryWrapper<Booking> bookingWrapper = new LambdaQueryWrapper<>();
        bookingWrapper.eq(Booking::getVenueId, venueId)
                .eq(Booking::getBookingDate, date)
                .in(Booking::getStatus, 0, 1, 2);
        List<Booking> bookingExisting = bookingMapper.selectList(bookingWrapper);
        for (Booking b : bookingExisting) {
            if (isTimeOverlap(timeSlot, b.getTimeSlot())) return 0;
        }

        return 1;
    }

    private boolean isTimeOverlap(String slot1, String slot2) {
        try {
            String[] p1 = slot1.split("-"), p2 = slot2.split("-");
            if (p1.length != 2 || p2.length != 2) return false;
            LocalTime s1 = LocalTime.parse(p1[0].trim(), DateTimeFormatter.ofPattern("H:mm"));
            LocalTime e1 = LocalTime.parse(p1[1].trim(), DateTimeFormatter.ofPattern("H:mm"));
            LocalTime s2 = LocalTime.parse(p2[0].trim(), DateTimeFormatter.ofPattern("H:mm"));
            LocalTime e2 = LocalTime.parse(p2[1].trim(), DateTimeFormatter.ofPattern("H:mm"));
            return s1.isBefore(e2) && s2.isBefore(e1);
        } catch (Exception e) { return false; }
    }
}
