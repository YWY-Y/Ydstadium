package com.ydstadium.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ydstadium.entity.CompetitionRegistration;

import java.util.List;
import java.util.Map;

public interface CompetitionRegistrationService extends IService<CompetitionRegistration> {

    boolean register(CompetitionRegistration registration);

    List<Map<String, Object>> getRegistrations(Long competitionId);
}