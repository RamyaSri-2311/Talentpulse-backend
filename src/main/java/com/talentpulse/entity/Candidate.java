package com.talentpulse.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "candidate")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidate extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long candidateId;

    @Column(nullable = false)
    private String name;

    private String email;
    private String phone;
    private String resumeRef;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private SourceChannel sourceChannel;

    @Enumerated(EnumType.STRING)
    @Column(length = 25)
    @Builder.Default
    private Status status = Status.APPLIED;

    public enum SourceChannel { PORTAL, REFERRAL, AGENCY, CAMPUS }

    public enum Status { APPLIED, SHORTLISTED, INTERVIEW_SCHEDULED, OFFERED, JOINED, REJECTED }
}
