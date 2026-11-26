package com.manacommunity.servicesplatform.domain.community;

import com.manacommunity.servicesplatform.domain.enums.ServiceUrgency;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "csp_community_facility_tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommunityFacilityTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_number", nullable = false, unique = true, length = 50)
    private String ticketNumber;

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "reported_by_id", nullable = false)
    private Long reportedById;

    @Column(name = "facility_name", nullable = false, length = 100) // e.g. "Elevator Block A", "Clubhouse Gym", "DG Set 2"
    private String facilityName;

    @Column(name = "location_details", length = 200)
    private String locationDetails;

    @Column(nullable = false, length = 200)
    private String issueTitle;

    @Column(columnDefinition = "TEXT")
    private String issueDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ServiceUrgency urgency = ServiceUrgency.NORMAL;

    @Column(name = "status", length = 50, nullable = false)
    @Builder.Default
    private String status = "OPEN"; // OPEN, ASSIGNED_TO_STAFF, IN_REPAIR, RESOLVED, CLOSED

    @Column(name = "assigned_staff_id")
    private Long assignedStaffId;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
