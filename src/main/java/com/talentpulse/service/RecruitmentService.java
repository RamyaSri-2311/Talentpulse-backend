package com.talentpulse.service;

import java.util.List;

import com.talentpulse.entity.Candidate;
import com.talentpulse.entity.InterviewRound;
import com.talentpulse.entity.JobRequisition;
import com.talentpulse.entity.OfferLetter;

public interface RecruitmentService {

    // ===== Requisitions =====
    List<JobRequisition> requisitions();

    JobRequisition getRequisition(Long id);

    JobRequisition saveRequisition(JobRequisition r);

    JobRequisition updateRequisitionStatus(Long id, JobRequisition.Status status);

    // ===== Candidates =====
    List<Candidate> candidates();

    Candidate getCandidate(Long id);

    Candidate saveCandidate(Candidate c);

    Candidate updateCandidateStatus(Long id, Candidate.Status status);

    // ===== Interviews =====
    List<InterviewRound> interviewsForCandidate(Long candidateId);

    InterviewRound scheduleInterview(InterviewRound round);

    InterviewRound recordOutcome(Long roundId, InterviewRound.Outcome outcome, String feedback);

    // ===== Offers =====
    List<OfferLetter> offersForCandidate(Long candidateId);

    OfferLetter issueOffer(OfferLetter offer);

    OfferLetter updateOfferStatus(Long offerId, OfferLetter.Status status);
}
