package com.talentpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.OfferLetter;

public interface OfferLetterRepository extends JpaRepository<OfferLetter, Long> {
    List<OfferLetter> findByCandidateId(Long candidateId);
}
