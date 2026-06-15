package com.talentpulse.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "goal_sheet")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalSheet extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long goalSheetId;

    private Long cycleId;
    private Long employeeId;
    private Long managerId;

    /** KRAs stored as JSON text, e.g. [{"goal":"...","weight":30,"achievement":"..."}]. */
    @Lob
    @Column(columnDefinition = "TEXT")
    private String goalsJSON;

    private Double selfRating;
    private Double managerRating;
    private Double finalRating;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private Status status = Status.DRAFT;

    public enum Status { DRAFT, SUBMITTED, REVIEWED, FINALISED }
}
