package com.manacommunity.servicesplatform.domain.community;

import com.manacommunity.servicesplatform.domain.enums.NocStatus;
import com.manacommunity.servicesplatform.domain.enums.NocType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "csp_society_noc_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocietyNocRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "noc_number", nullable = false, unique = true, length = 50)
    private String nocNumber;

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @Column(name = "unit_number", nullable = false, length = 50)
    private String unitNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "noc_type", nullable = false)
    private NocType nocType;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "security_deposit_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal securityDepositAmount = BigDecimal.ZERO;

    @Column(name = "deposit_payment_intent_id", length = 100)
    private String depositPaymentIntentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private NocStatus status = NocStatus.SUBMITTED;

    @Column(name = "lift_protection_installed")
    @Builder.Default
    private Boolean liftProtectionInstalled = false;

    @Column(name = "debris_management_plan", columnDefinition = "TEXT")
    private String debrisManagementPlan;

    @Column(name = "committee_approver_id")
    private Long committeeApproverId;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
