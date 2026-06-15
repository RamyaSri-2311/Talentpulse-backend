package com.talentpulse.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "salary_structure")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalaryStructure extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long structureId;

    /** Grade this structure applies to. */
    private Long gradeId;

    /** Basic pay as a percentage of CTC/monthly gross. */
    private BigDecimal basicPercent;

    /** HRA as a percentage of basic. */
    private BigDecimal hraPercent;

    /** Other fixed allowances (monthly amount). */
    private BigDecimal allowances;

    /** Free-form deduction rules, e.g. "PF:12%;PT:200". */
    @Column(length = 1000)
    private String deductionRules;

    private LocalDate effectiveDate;
}
