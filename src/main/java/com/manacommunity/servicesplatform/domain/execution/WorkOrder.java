package com.manacommunity.servicesplatform.domain.execution;

import com.manacommunity.servicesplatform.domain.catalog.ServiceProvider;
import com.manacommunity.servicesplatform.domain.enums.WorkOrderStatus;
import com.manacommunity.servicesplatform.domain.request.ServiceRequest;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "csp_work_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "work_order_number", nullable = false, unique = true, length = 50)
    private String workOrderNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_request_id", nullable = false, unique = true)
    private ServiceRequest serviceRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private ServiceProvider provider;

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "scheduled_start")
    private LocalDateTime scheduledStart;

    @Column(name = "scheduled_end")
    private LocalDateTime scheduledEnd;

    @Column(name = "actual_start")
    private LocalDateTime actualStart;

    @Column(name = "actual_end")
    private LocalDateTime actualEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private WorkOrderStatus status = WorkOrderStatus.CREATED;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "checklist_json", columnDefinition = "TEXT")
    private String checklistJson;

    @Column(name = "materials_used_json", columnDefinition = "TEXT")
    private String materialsUsedJson;

    @Column(name = "before_photo_urls", columnDefinition = "TEXT")
    private String beforePhotoUrls;

    @Column(name = "after_photo_urls", columnDefinition = "TEXT")
    private String afterPhotoUrls;

    @Column(name = "resident_signoff")
    @Builder.Default
    private Boolean residentSignoff = false;

    @Column(name = "resident_signoff_at")
    private LocalDateTime residentSignoffAt;

    @Column(name = "provider_signoff")
    @Builder.Default
    private Boolean providerSignoff = false;

    @Column(name = "provider_signoff_at")
    private LocalDateTime providerSignoffAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
