package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Competition;
import com.ydstadium.entity.CompetitionRegistration;
import com.ydstadium.entity.Member;
import com.ydstadium.mapper.CompetitionMapper;
import com.ydstadium.mapper.CompetitionRegistrationMapper;
import com.ydstadium.mapper.MemberMapper;
import com.ydstadium.service.CompetitionRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CompetitionRegistrationServiceImpl extends ServiceImpl<CompetitionRegistrationMapper, CompetitionRegistration> implements CompetitionRegistrationService {

    @Autowired
    private CompetitionMapper competitionMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Override
    public boolean register(CompetitionRegistration registration) {
        LambdaQueryWrapper<CompetitionRegistration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompetitionRegistration::getCompetitionId, registration.getCompetitionId())
                .eq(CompetitionRegistration::getMemberId, registration.getMemberId())
                .eq(CompetitionRegistration::getStatus, 1);
        if (count(wrapper) > 0) {
            throw new IllegalArgumentException("您已报名该比赛");
        }

        Competition competition = competitionMapper.selectById(registration.getCompetitionId());
        if (competition == null) {
            throw new IllegalArgumentException("比赛不存在");
        }
        if (competition.getMaxParticipants() != null) {
            long currentCount = count(new LambdaQueryWrapper<CompetitionRegistration>()
                    .eq(CompetitionRegistration::getCompetitionId, registration.getCompetitionId())
                    .eq(CompetitionRegistration::getStatus, 1));
            if (currentCount >= competition.getMaxParticipants()) {
                throw new IllegalArgumentException("报名人数已达上限");
            }
        }

        if (registration.getStatus() == null) registration.setStatus(1);
        return save(registration);
    }

    @Override
    public List<Map<String, Object>> getRegistrations(Long competitionId) {
        List<CompetitionRegistration> registrations = list(
                new LambdaQueryWrapper<CompetitionRegistration>()
                        .eq(CompetitionRegistration::getCompetitionId, competitionId)
                        .eq(CompetitionRegistration::getStatus, 1)
                        .orderByAsc(CompetitionRegistration::getCreateTime)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (CompetitionRegistration r : registrations) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());
            item.put("competitionId", r.getCompetitionId());
            item.put("memberId", r.getMemberId());
            item.put("status", r.getStatus());
            item.put("createTime", r.getCreateTime());

            Member member = memberMapper.selectById(r.getMemberId());
            if (member != null) {
                item.put("memberName", member.getName());
                item.put("memberPhone", member.getPhone());
            }
            result.add(item);
        }
        return result;
    }
}