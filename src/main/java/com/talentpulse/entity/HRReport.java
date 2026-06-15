package com.talentpulse.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hr_report")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HRReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    /** Department/Grade/Period/CostCentre */
    private String scope;

    /** Serialized metric snapshot (JSON). */
    @Lob
    @Column(columnDefinition = "TEXT")
    private String metrics;

    private LocalDateTime generatedDate;

    @PrePersist
    void onCreate() {
        if (generatedDate == null) {
			generatedDate = LocalDateTime.now();
		}
    }
}
