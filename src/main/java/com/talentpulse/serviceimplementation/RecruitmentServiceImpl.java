package com.talentpulse.serviceimplementation;

import com.talentpulse.common.ResourceNotFoundException;
import com.talentpulse.entity.Candidate;
import com.talentpulse.entity.InterviewRound;
import com.talentpulse.entity.JobRequisition;
import com.talentpulse.entity.OfferLetter;
import com.talentpulse.repository.CandidateRepository;
import com.talentpulse.repository.InterviewRoundRepository;
import com.talentpulse.repository.JobRequisitionRepository;
import com.talentpulse.repository.OfferLetterRepository;
import com.talentpulse.service.RecruitmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RecruitmentServiceImpl implements RecruitmentService {

    private final JobRequisitionRepository requisitionRepo;
    private final CandidateRepository candidateRepo;
    private final InterviewRoundRepository interviewRepo;
    private final OfferLetterRepository offerRepo;

    // ===== Requisitions =====
    @Override
    public List<JobRequisition> requisitions() { return requisitionRepo.findAll(); }

    @Override
    public JobRequisition getRequisition(Long id) {
        return requisitionRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("JobRequisition", id));
    }

    @Override
    public JobRequisition saveRequisition(JobRequisition r) { return requisitionRepo.save(r); }

    @Override
    public JobRequisition updateRequisitionStatus(Long id, JobRequisition.Status status) {
        JobRequisition r = getRequisition(id);
        r.setStatus(status);
        return requisitionRepo.save(r);
    }

    // ===== Candidates =====
    @Override
    public List<Candidate> candidates() { return candidateRepo.findAll(); }

    @Override
    public Candidate getCandidate(Long id) {
        return candidateRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Candidate", id));
    }

    @Override
    public Candidate saveCandidate(Candidate c) { return candidateRepo.save(c); }

    @Override
    public Candidate updateCandidateStatus(Long id, Candidate.Status status) {
        Candidate c = getCandidate(id);
        c.setStatus(status);
        return candidateRepo.save(c);
    }

    // ===== Interviews =====
    @Override
    public List<InterviewRound> interviewsForCandidate(Long candidateId) {
        return interviewRepo.findByCandidateId(candidateId);
    }

    @Override
    public InterviewRound scheduleInterview(InterviewRound round) {
        InterviewRound saved = interviewRepo.save(round);
        // Mark candidate as interview scheduled
        candidateRepo.findById(round.getCandidateId()).ifPresent(c -> {
            c.setStatus(Candidate.Status.INTERVIEW_SCHEDULED);
            candidateRepo.save(c);
        });
        return saved;
    }

    @Override
    public InterviewRound recordOutcome(Long roundId, InterviewRound.Outcome outcome, String feedback) {
        InterviewRound round = interviewRepo.findById(roundId)
                .orElseThrow(() -> new ResourceNotFoundException("InterviewRound", roundId));
        round.setOutcome(outcome);
        round.setFeedback(feedback);
        return interviewRepo.save(round);
    }

    // ===== Offers =====
    @Override
    public List<OfferLetter> offersForCandidate(Long candidateId) {
        return offerRepo.findByCandidateId(candidateId);
    }

    @Override
    public OfferLetter issueOffer(OfferLetter offer) {
        offer.setStatus(OfferLetter.Status.ISSUED);
        if (offer.getIssuedDate() == null) offer.setIssuedDate(LocalDate.now());
        OfferLetter saved = offerRepo.save(offer);
        updateCandidateStatus(offer.getCandidateId(), Candidate.Status.OFFERED);
        return saved;
    }

    @Override
    public OfferLetter updateOfferStatus(Long offerId, OfferLetter.Status status) {
        OfferLetter offer = offerRepo.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("OfferLetter", offerId));
        offer.setStatus(status);
        OfferLetter saved = offerRepo.save(offer);
        if (status == OfferLetter.Status.ACCEPTED) {
            updateCandidateStatus(offer.getCandidateId(), Candidate.Status.JOINED);
            if (offer.getRequisitionId() != null) {
                updateRequisitionStatus(offer.getRequisitionId(), JobRequisition.Status.FILLED);
            }
        } else if (status == OfferLetter.Status.DECLINED) {
            updateCandidateStatus(offer.getCandidateId(), Candidate.Status.REJECTED);
        }
        return saved;
    }
}
