package com.talentpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.PromotionRecommendation;

public interface PromotionRecommendationRepository extends JpaRepository<PromotionRecommendation, Long> {
    List<PromotionRecommendation> findByStatus(PromotionRecommendation.Status status);
    List<PromotionRecommendation> findByEmployeeId(Long employeeId);
}
