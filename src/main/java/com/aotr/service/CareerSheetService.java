package com.aotr.service;

import com.aotr.dto.response.CareerSkillResponse;
import com.aotr.repository.CareerSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CareerSheetService {
    private final CareerSkillRepository skills;

    public CareerSheetService(CareerSkillRepository skills) {
        this.skills = skills;
    }

    @Transactional(readOnly = true)
    public List<CareerSkillResponse> verifiedSkills(UUID ownerId) {
        return skills.findAllByUserIdAndVerifiedTrue(ownerId).stream()
                .map(CareerSkillResponse::from).toList();
    }
}
