package com.ydstadium.vo;

import com.ydstadium.entity.MemberCourse;
import lombok.Data;

@Data
public class MemberCourseVO extends MemberCourse {
    private String memberName;
    private String courseName;
    private String coachName;
    private Integer remainingHours;
}