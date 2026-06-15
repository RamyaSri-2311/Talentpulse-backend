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

import com.talentpulse.entity.Candidate;
import com.talentpulse.entity.InterviewRound;
import com.talentpulse.entity.JobRequisition;
import com.talentpulse.entity.OfferLetter;
import com.talentpulse.service.RecruitmentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recruitment")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','HRBP','RECRUITER')")
public class RecruitmentController {

    private final RecruitmentService service;

    // ===== Requisitions =====
    @GetMapping("/requisitions")
    public List<JobRequisition> requisitions() { return service.requisitions(); }

    @GetMapping("/requisitions/{id}")
    public JobRequisition requisition(@PathVariable Long id) { return service.getRequisition(id); }

    @PostMapping("/requisitions")
    public JobRequisition createRequisition(@RequestBody JobRequisition r) { return service.saveRequisition(r); }

    @PatchMapping("/requisitions/{id}/status")
    public JobRequisition requisitionStatus(@PathVariable Long id, @RequestParam JobRequisition.Status status) {
        return service.updateRequisitionStatus(id, status);
    }

    // ===== Candidates =====
    @GetMapping("/candidates")
    public List<Candidate> candidates() { return service.candidates(); }

    @GetMapping("/candidates/{id}")
    public Candidate candidate(@PathVariable Long id) { return service.getCandidate(id); }

    @PostMapping("/candidates")
    public Candidate createCandidate(@RequestBody Candidate c) { return service.saveCandidate(c); }

    @PatchMapping("/candidates/{id}/status")
    public Candidate candidateStatus(@PathVariable Long id, @RequestParam Candidate.Status status) {
        return service.updateCandidateStatus(id, status);
    }

    // ===== Interviews =====
    @GetMapping("/candidates/{candidateId}/interviews")
    public List<InterviewRound> interviews(@PathVariable Long candidateId) {
        return service.interviewsForCandidate(candidateId);
    }

    @PostMapping("/interviews")
    public InterviewRound schedule(@RequestBody InterviewRound round) { return service.scheduleInterview(round); }

    @PatchMapping("/interviews/{roundId}/outcome")
    public InterviewRound outcome(@PathVariable Long roundId,
                                  @RequestParam InterviewRound.Outcome outcome,
                                  @RequestParam(required = false) String feedback) {
        return service.recordOutcome(roundId, outcome, feedback);
    }

    // ===== Offers =====
    @GetMapping("/candidates/{candidateId}/offers")
    public List<OfferLetter> offers(@PathVariable Long candidateId) {
        return service.offersForCandidate(candidateId);
    }

    @PostMapping("/offers")
    public OfferLetter issueOffer(@RequestBody OfferLetter offer) { return service.issueOffer(offer); }

    @PatchMapping("/offers/{offerId}/status")
    public OfferLetter offerStatus(@PathVariable Long offerId, @RequestParam OfferLetter.Status status) {
        return service.updateOfferStatus(offerId, status);
    }
}
