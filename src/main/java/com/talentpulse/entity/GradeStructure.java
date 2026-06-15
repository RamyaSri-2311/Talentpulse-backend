package com.talentpulse.entity;

import java.math.BigDecimal;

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
@Table(name = "grade_structure")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeStructure extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long gradeId;

    @Column(nullable = false)
    private String gradeName;

    private String band;

    private BigDecimal minSalary;
    private BigDecimal maxSalary;

    /** Annual leave entitlement (days) associated with this grade. */
    private Integer leaveEntitlement;
}
