package com.ydstadium.vo;

import com.ydstadium.entity.Course;
import lombok.Data;

@Data
public class CourseVO extends Course {
    private String coachName;
}
