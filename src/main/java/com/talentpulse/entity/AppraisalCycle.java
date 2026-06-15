package com.talentpulse.entity;

import java.time.LocalDate;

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
@Table(name = "appraisal_cycle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppraisalCycle extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cycleId;

    @Column(nullable = false)
    private String name;

    private Integer year;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Type type;

    private LocalDate goalSettingStart;
    private LocalDate goalSettingEnd;
    private LocalDate reviewStart;
    private LocalDate reviewEnd;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private Status status = Status.UPCOMING;

    public enum Type { MID_YEAR, ANNUAL }

    public enum Status { UPCOMING, ACTIVE, CLOSED }
}
