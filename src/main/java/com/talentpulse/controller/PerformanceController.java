package com.talentpulse.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.talentpulse.config.SecurityUtils;
import com.talentpulse.entity.AppraisalCycle;
import com.talentpulse.entity.GoalSheet;
import com.talentpulse.entity.PromotionRecommendation;
import com.talentpulse.service.PerformanceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/performance")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService service;

    // ===== Cycles =====
    @GetMapping("/cycles")
    public List<AppraisalCycle> cycles() { return service.cycles(); }

    @PostMapping("/cycles")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP')")
    public AppraisalCycle createCycle(@RequestBody AppraisalCycle c) { return service.saveCycle(c); }

    @PatchMapping("/cycles/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP')")
    public AppraisalCycle cycleStatus(@PathVariable Long id, @RequestParam AppraisalCycle.Status status) {
        return service.updateCycleStatus(id, status);
    }

    // ===== Goal sheets =====
    @GetMapping("/goalsheets/employee/{employeeId}")
    public List<GoalSheet> byEmployee(@PathVariable Long employeeId) {
        return service.goalSheetsForEmployee(employeeId);
    }

    @GetMapping("/goalsheets/manager/{managerId}")
    @PreAuthorize("hasAnyRole('MANAGER','HRBP','ADMIN')")
    public List<GoalSheet> byManager(@PathVariable Long managerId) {
        return service.goalSheetsForManager(managerId);
    }

    @PostMapping("/goalsheets")
    public GoalSheet create(@RequestBody GoalSheet g) { return service.saveGoalSheet(g); }

    @PatchMapping("/goalsheets/{id}/self-review")
    public GoalSheet selfReview(@PathVariable Long id,
                                @RequestParam(required = false) String goalsJSON,
                                @RequestParam Double selfRating) {
        return service.submitSelfReview(id, goalsJSON, selfRating);
    }

    @PatchMapping("/goalsheets/{id}/manager-review")
    @PreAuthorize("hasAnyRole('MANAGER','HRBP','ADMIN')")
    public GoalSheet managerReview(@PathVariable Long id,
                                   @RequestParam Double managerRating,
                                   @RequestParam(required = false) Double finalRating) {
        return service.managerReview(id, managerRating, finalRating);
    }

    @PatchMapping("/goalsheets/{id}/finalise")
    @PreAuthorize("hasAnyRole('HRBP','ADMIN')")
    public GoalSheet finalise(@PathVariable Long id) { return service.finalise(id); }

    // ===== Promotions =====
    @GetMapping("/promotions")
    @PreAuthorize("hasAnyRole('MANAGER','HRBP','ADMIN')")
    public List<PromotionRecommendation> promotions() { return service.promotions(); }

    @PostMapping("/promotions")
    @PreAuthorize("hasAnyRole('MANAGER','HRBP','ADMIN')")
    public PromotionRecommendation recommend(@RequestBody PromotionRecommendation rec) {
        if (rec.getRecommendedBy() == null) {
			rec.setRecommendedBy(SecurityUtils.currentUserId());
		}
        return service.recommend(rec);
    }

    @PatchMapping("/promotions/{id}/status")
    @PreAuthorize("hasAnyRole('HRBP','ADMIN')")
    public PromotionRecommendation decide(@PathVariable Long id, @RequestParam PromotionRecommendation.Status status) {
        return service.decidePromotion(id, status);
    }
}
