package com.manacommunity.api.controller;

import com.manacommunity.api.email.*;
import com.manacommunity.api.service.*;
import com.manacommunity.common.enums.*;
import com.manacommunity.common.model.Community;
import com.manacommunity.api.dto.CommunityModuleBulkRequest;
import com.manacommunity.api.dto.CommunityModuleResponse;
import com.manacommunity.api.service.CommunityModuleService;
import com.manacommunity.api.user.service.LoggedInUserService;
import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/community-modules")
@RequiredArgsConstructor
public class CommunityModuleController {

    private final CommunityModuleService communityModuleService;
    private final LoggedInUserService loggedInUserService;

    @GetMapping("/{communityId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','COMMUNITY_ADMIN')")
    public ResponseEntity<List<CommunityModuleResponse>> getModules(
            @PathVariable Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser caller = loggedInUserService.resolve(principal);
        if (caller == null) {
            throw new UnauthorizedActionException("Authentication required");
        }
        if (!caller.hasRole("SUPER_ADMIN") && !caller.hasRole("ROLE_SUPER_ADMIN")) {
            Long callerCommunityId = caller.getCommunity() != null ? caller.getCommunity().getId() : null;
            if (callerCommunityId == null || !callerCommunityId.equals(communityId)) {
                throw new UnauthorizedActionException("Cross-community module read denied");
            }
        }
        return ResponseEntity.ok(communityModuleService.getModulesForCommunity(communityId));
    }

    @GetMapping("/{communityId}/keys")
    public ResponseEntity<List<String>> getEnabledKeys(@PathVariable Long communityId) {
        return ResponseEntity.ok(communityModuleService.getEnabledModuleKeys(communityId));
    }

    @PutMapping("/{communityId}/toggle")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<CommunityModuleResponse> toggleModule(
            @PathVariable Long communityId,
            @RequestBody Map<String, Object> body) {
        String moduleKey = (String) body.get("moduleKey");
        boolean enabled = (Boolean) body.getOrDefault("enabled", true);
        return ResponseEntity.ok(communityModuleService.toggleModule(communityId, moduleKey, enabled));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<CommunityModuleResponse>> bulkUpdate(
            @Valid @RequestBody CommunityModuleBulkRequest request) {
        return ResponseEntity.ok(communityModuleService.bulkUpdate(request));
    }

    @PostMapping("/{communityId}/initialize")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> initializeModules(@PathVariable Long communityId) {
        communityModuleService.initializeModulesForCommunity(communityId);
        return ResponseEntity.ok().build();
    }
}



