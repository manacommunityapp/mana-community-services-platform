package com.manacommunity.servicesplatform.repository;

import com.manacommunity.servicesplatform.domain.community.CommunityFacilityTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommunityFacilityTicketRepository extends JpaRepository<CommunityFacilityTicket, Long> {
    List<CommunityFacilityTicket> findByCommunityIdOrderByCreatedAtDesc(Long communityId);
    List<CommunityFacilityTicket> findByReportedByIdOrderByCreatedAtDesc(Long reportedById);
    Optional<CommunityFacilityTicket> findByTicketNumber(String ticketNumber);
}
