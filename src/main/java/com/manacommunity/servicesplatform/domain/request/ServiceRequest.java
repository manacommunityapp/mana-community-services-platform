package com.manacommunity.servicesplatform.domain.request;

import com.manacommunity.servicesplatform.domain.catalog.ProviderServiceOffering;
import com.manacommunity.servicesplatform.domain.catalog.ServiceCategory;
import com.manacommunity.servicesplatform.domain.catalog.ServiceProvider;
import com.manacommunity.servicesplatform.domain.enums.ServiceRequestStatus;
import com.manacommunity.servicesplatform.domain.enums.ServiceUrgency;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "csp_service_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_number", nullable = false, unique = true, length = 50)
    private String requestNumber;

    @Column(name = "requester_id", nullable = false)
    private Long requesterId;

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "unit_number", length = 50)
    private String unitNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategory category;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "preferred_date")
    private LocalDate preferredDate;

    @Column(name = "preferred_time_slot", length = 50)
    private String preferredTimeSlot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ServiceUrgency urgency = ServiceUrgency.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ServiceRequestStatus status = ServiceRequestStatus.SUBMITTED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_provider_id")
    private ServiceProvider assignedProvider;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_offering_id")
    private ProviderServiceOffering assignedOffering;

    @Column(name = "estimated_cost", precision = 12, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "actual_cost", precision = 12, scale = 2)
    private BigDecimal actualCost;

    @Column(name = "payment_intent_id", length = 100)
    private String paymentIntentId;

    @Column(name = "custom_field_values", columnDefinition = "TEXT")
    private String customFieldValues;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
