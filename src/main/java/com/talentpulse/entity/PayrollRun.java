package com.talentpulse.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payroll_run",
        uniqueConstraints = @UniqueConstraint(columnNames = {"month", "year"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollRun extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long payrollRunId;

    @Column(name = "month")
    private Integer month;

    @Column(name = "year")
    private Integer year;

    private Long processedBy;
    private LocalDate processedDate;

    @Builder.Default
    private BigDecimal totalGross = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal totalDeductions = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal totalNet = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private Status status = Status.DRAFT;

    public enum Status { DRAFT, PROCESSED, APPROVED, DISBURSED }
}
