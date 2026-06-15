package com.talentpulse.serviceimplementation;

import com.talentpulse.common.ResourceNotFoundException;
import com.talentpulse.entity.AppraisalCycle;
import com.talentpulse.entity.Employee;
import com.talentpulse.entity.GoalSheet;
import com.talentpulse.entity.Notification;
import com.talentpulse.entity.PromotionRecommendation;
import com.talentpulse.repository.AppraisalCycleRepository;
import com.talentpulse.repository.EmployeeRepository;
import com.talentpulse.repository.GoalSheetRepository;
import com.talentpulse.repository.PromotionRecommendationRepository;
import com.talentpulse.repository.UserRepository;
import com.talentpulse.service.NotificationService;
import com.talentpulse.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PerformanceServiceImpl implements PerformanceService {

    private final AppraisalCycleRepository cycleRepo;
    private final GoalSheetRepository goalRepo;
    private final PromotionRecommendationRepository promotionRepo;
    private final EmployeeRepository employeeRepo;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    // ===== Cycles =====
    @Override
    public List<AppraisalCycle> cycles() { return cycleRepo.findAll(); }

    @Override
    public AppraisalCycle getCycle(Long id) {
        return cycleRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("AppraisalCycle", id));
    }

    @Override
    public AppraisalCycle saveCycle(AppraisalCycle c) { return cycleRepo.save(c); }

    @Override
    public AppraisalCycle updateCycleStatus(Long id, AppraisalCycle.Status status) {
        AppraisalCycle c = getCycle(id);
        c.setStatus(status);
        return cycleRepo.save(c);
    }

    // ===== Goal sheets =====
    @Override
    public List<GoalSheet> goalSheetsForEmployee(Long employeeId) { return goalRepo.findByEmployeeId(employeeId); }

    @Override
    public List<GoalSheet> goalSheetsForManager(Long managerId) { return goalRepo.findByManagerId(managerId); }

    @Override
    public GoalSheet getGoalSheet(Long id) {
        return goalRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("GoalSheet", id));
    }

    @Override
    public GoalSheet saveGoalSheet(GoalSheet g) { return goalRepo.save(g); }

    @Override
    public GoalSheet submitSelfReview(Long id, String goalsJSON, Double selfRating) {
        GoalSheet g = getGoalSheet(id);
        if (goalsJSON != null) g.setGoalsJSON(goalsJSON);
        g.setSelfRating(selfRating);
        g.setStatus(GoalSheet.Status.SUBMITTED);
        GoalSheet saved = goalRepo.save(g);
        notifyUser(g.getManagerId(), "A goal sheet has been submitted for your review", Notification.Category.APPRAISAL);
        return saved;
    }

    @Override
    public GoalSheet managerReview(Long id, Double managerRating, Double finalRating) {
        GoalSheet g = getGoalSheet(id);
        g.setManagerRating(managerRating);
        g.setFinalRating(finalRating != null ? finalRating : managerRating);
        g.setStatus(GoalSheet.Status.REVIEWED);
        GoalSheet saved = goalRepo.save(g);
        notifyUser(g.getEmployeeId(), "Your appraisal has been reviewed by your manager", Notification.Category.APPRAISAL);
        return saved;
    }

    @Override
    public GoalSheet finalise(Long id) {
        GoalSheet g = getGoalSheet(id);
        g.setStatus(GoalSheet.Status.FINALISED);
        return goalRepo.save(g);
    }

    // ===== Promotions =====
    @Override
    public List<PromotionRecommendation> promotions() { return promotionRepo.findAll(); }

    @Override
    public PromotionRecommendation recommend(PromotionRecommendation rec) {
        rec.setStatus(PromotionRecommendation.Status.RECOMMENDED);
        return promotionRepo.save(rec);
    }

    @Override
    public PromotionRecommendation decidePromotion(Long id, PromotionRecommendation.Status status) {
        PromotionRecommendation rec = promotionRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PromotionRecommendation", id));
        rec.setStatus(status);
        PromotionRecommendation saved = promotionRepo.save(rec);
        if (status == PromotionRecommendation.Status.APPROVED && rec.getRecommendedGradeId() != null) {
            employeeRepo.findById(rec.getEmployeeId()).ifPresent((Employee e) -> {
                e.setGradeId(rec.getRecommendedGradeId());
                employeeRepo.save(e);
            });
            notifyUser(rec.getEmployeeId(), "Congratulations! Your promotion has been approved", Notification.Category.APPRAISAL);
        }
        return saved;
    }

    private void notifyUser(Long employeeId, String message, Notification.Category category) {
        if (employeeId == null) return;
        userRepository.findByEmployeeId(employeeId)
                .ifPresent(u -> notificationService.notify(u.getUserId(), message, category));
    }
}
