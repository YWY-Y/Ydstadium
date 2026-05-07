package com.ydstadium.vo;

import lombok.Data;

import java.util.List;

@Data
public class CourseMemberVO {
    private Long courseId;
    private String courseName;
    private Integer courseType;
    private Integer totalBookings;
    private List<MemberSimpleVO> members;
}
