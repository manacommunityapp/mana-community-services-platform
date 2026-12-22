package com.manacommunity.servicesplatform.repository;

import com.manacommunity.servicesplatform.domain.community.SocietyNocRequest;
import com.manacommunity.servicesplatform.domain.enums.NocStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SocietyNocRequestRepository extends JpaRepository<SocietyNocRequest, Long> {
    List<SocietyNocRequest> findByApplicantIdOrderByCreatedAtDesc(Long applicantId);
    List<SocietyNocRequest> findByCommunityIdAndStatus(Long communityId, NocStatus status);
    Optional<SocietyNocRequest> findByNocNumber(String nocNumber);
}
