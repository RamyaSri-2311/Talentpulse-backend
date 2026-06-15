package com.talentpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.InterviewRound;

public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {
    List<InterviewRound> findByCandidateId(Long candidateId);
    List<InterviewRound> findByRequisitionId(Long requisitionId);
    List<InterviewRound> findByInterviewerId(Long interviewerId);
}
