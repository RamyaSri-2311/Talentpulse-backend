package com.talentpulse.service;

import java.util.List;

import com.talentpulse.entity.AppraisalCycle;
import com.talentpulse.entity.GoalSheet;
import com.talentpulse.entity.PromotionRecommendation;

public interface PerformanceService {

    // ===== Cycles =====
    List<AppraisalCycle> cycles();

    AppraisalCycle getCycle(Long id);

    AppraisalCycle saveCycle(AppraisalCycle c);

    AppraisalCycle updateCycleStatus(Long id, AppraisalCycle.Status status);

    // ===== Goal sheets =====
    List<GoalSheet> goalSheetsForEmployee(Long employeeId);

    List<GoalSheet> goalSheetsForManager(Long managerId);

    GoalSheet getGoalSheet(Long id);

    GoalSheet saveGoalSheet(GoalSheet g);

    GoalSheet submitSelfReview(Long id, String goalsJSON, Double selfRating);

    GoalSheet managerReview(Long id, Double managerRating, Double finalRating);

    GoalSheet finalise(Long id);

    // ===== Promotions =====
    List<PromotionRecommendation> promotions();

    PromotionRecommendation recommend(PromotionRecommendation rec);

    PromotionRecommendation decidePromotion(Long id, PromotionRecommendation.Status status);
}
