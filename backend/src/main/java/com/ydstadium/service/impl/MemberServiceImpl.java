package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Booking;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.Member;
import com.ydstadium.entity.Venue;
import com.ydstadium.mapper.BookingMapper;
import com.ydstadium.mapper.CoachMapper;
import com.ydstadium.mapper.CourseMapper;
import com.ydstadium.mapper.MemberMapper;
import com.ydstadium.mapper.VenueMapper;
import com.ydstadium.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CoachMapper coachMapper;

    @Autowired
    private VenueMapper venueMapper;

    @Override
    public List<Map<String, Object>> getMemberCourses(Long memberId) {
        List<Booking> bookings = bookingMapper.selectList(
                new LambdaQueryWrapper<Booking>()
                        .eq(Booking::getMemberId, memberId)
                        .in(Booking::getStatus, 0, 1, 2)
                        .orderByDesc(Booking::getBookingDate)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (Booking b : bookings) {
            Map<String, Object> item = new HashMap<>();
            item.put("bookingId", b.getId());
            item.put("bookingDate", b.getBookingDate());
            item.put("timeSlot", b.getTimeSlot());
            item.put("status", b.getStatus());
            item.put("totalHours", b.getTotalHours() == null ? 0 : b.getTotalHours());
            item.put("usedHours", b.getUsedHours() == null ? 0 : b.getUsedHours());

            Course course = courseMapper.selectById(b.getCourseId());
            if (course != null) {
                item.put("courseName", course.getName());
                Coach coach = coachMapper.selectById(course.getCoachId());
                item.put("coachName", coach != null ? coach.getName() : "");
                item.put("duration", course.getDuration());
            }

            Venue venue = venueMapper.selectById(b.getVenueId());
            item.put("venueName", venue != null ? venue.getName() : "");

            result.add(item);
        }
        return result;
    }
}
