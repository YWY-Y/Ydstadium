package com.ydstadium.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ydstadium.entity.Member;

import java.util.List;
import java.util.Map;

public interface MemberService extends IService<Member> {

    List<Map<String, Object>> getMemberCourses(Long memberId);
}
