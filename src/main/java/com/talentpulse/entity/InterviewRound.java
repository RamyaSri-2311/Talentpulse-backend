package com.talentpulse.entity;

import java.time.LocalDateTime;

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
@Table(name = "interview_round")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewRound extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roundId;

    private Long candidateId;
    private Long requisitionId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RoundType roundType;

    private Long interviewerId;
    private LocalDateTime scheduledDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private Outcome outcome = Outcome.PENDING;

    @Column(length = 2000)
    private String feedback;

    public enum RoundType { HR, TECHNICAL, MANAGERIAL, FINAL }

    public enum Outcome { PASS, FAIL, HOLD, PENDING }
}
