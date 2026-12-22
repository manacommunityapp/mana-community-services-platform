package com.manacommunity.servicesplatform.service;

import com.manacommunity.servicesplatform.domain.community.CommunityFacilityTicket;
import com.manacommunity.servicesplatform.domain.community.SocietyNocRequest;
import com.manacommunity.servicesplatform.domain.enums.NocStatus;
import com.manacommunity.servicesplatform.dto.CreateNocRequestDto;
import com.manacommunity.servicesplatform.repository.CommunityFacilityTicketRepository;
import com.manacommunity.servicesplatform.repository.SocietyNocRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommunityFacilityAndNocService {

    private final SocietyNocRequestRepository nocRepository;
    private final CommunityFacilityTicketRepository ticketRepository;

    @Transactional
    public SocietyNocRequest createNocRequest(CreateNocRequestDto dto) {
        String nocNumber = "NOC-" + dto.getNocType().name() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        SocietyNocRequest noc = SocietyNocRequest.builder()
                .nocNumber(nocNumber)
                .communityId(dto.getCommunityId())
                .applicantId(dto.getApplicantId())
                .unitNumber(dto.getUnitNumber())
                .nocType(dto.getNocType())
                .scheduledDate(dto.getScheduledDate())
                .securityDepositAmount(dto.getDepositAmount() != null ? dto.getDepositAmount() : BigDecimal.ZERO)
                .liftProtectionInstalled(Boolean.TRUE.equals(dto.getLiftProtectionInstalled()))
                .debrisManagementPlan(dto.getDebrisManagementPlan())
                .status(NocStatus.SUBMITTED)
                .build();

        return nocRepository.save(noc);
    }

    @Transactional
    public SocietyNocRequest approveNoc(Long nocId, Long committeeApproverId) {
        SocietyNocRequest noc = nocRepository.findById(nocId)
                .orElseThrow(() -> new IllegalArgumentException("NOC not found: " + nocId));

        noc.setStatus(NocStatus.APPROVED);
        noc.setCommitteeApproverId(committeeApproverId);
        noc.setApprovedAt(LocalDateTime.now());
        return nocRepository.save(noc);
    }

    @Transactional
    public CommunityFacilityTicket createFacilityTicket(CommunityFacilityTicket ticket) {
        ticket.setTicketNumber("FAC-" + System.currentTimeMillis());
        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<SocietyNocRequest> getNocsForApplicant(Long applicantId) {
        return nocRepository.findByApplicantIdOrderByCreatedAtDesc(applicantId);
    }

    @Transactional(readOnly = true)
    public List<CommunityFacilityTicket> getTicketsForCommunity(Long communityId) {
        return ticketRepository.findByCommunityIdOrderByCreatedAtDesc(communityId);
    }
}
