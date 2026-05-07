package com.ydstadium.vo;

import lombok.Data;

import java.util.List;

@Data
public class CoachSummaryVO {
    private Long coachId;
    private String coachName;
    private String phone;
    private Integer totalCourses;
    private List<CourseMemberVO> courses;
}
