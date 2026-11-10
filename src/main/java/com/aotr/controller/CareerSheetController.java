package com.aotr.controller;

import com.aotr.dto.response.CareerSkillResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.CareerSheetService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/career-sheet")
public class CareerSheetController {
    private final CareerSheetService careerSheet;
    private final OwnershipAuthorizationService ownership;

    public CareerSheetController(CareerSheetService careerSheet,
                                 OwnershipAuthorizationService ownership) {
        this.careerSheet = careerSheet;
        this.ownership = ownership;
    }

    @GetMapping("/skills")
    List<CareerSkillResponse> verifiedSkills(Authentication authentication) {
        return careerSheet.verifiedSkills(ownership.requireUser(authentication));
    }
}
