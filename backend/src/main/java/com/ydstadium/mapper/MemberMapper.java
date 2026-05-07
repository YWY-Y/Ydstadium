package com.ydstadium.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ydstadium.entity.Member;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper extends BaseMapper<Member> {
}
