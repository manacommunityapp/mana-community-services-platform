package com.manacommunity.api.controller;

import com.manacommunity.api.email.*;
import com.manacommunity.api.service.*;
import com.manacommunity.common.enums.*;
import com.manacommunity.common.model.Community;
import com.manacommunity.api.dto.GroupRequest;
import com.manacommunity.api.dto.GroupResponse;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.api.user.service.LoggedInUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final LoggedInUserService loggedInUserService;

    private final List<GroupResponse> mockGroups = new ArrayList<>(List.of(
        GroupResponse.builder()
            .id(1L)
            .name("Sports & Fitness Club")
            .slug("sports-fitness-club")
            .description("Official group for cricket, football, badminton, and fitness enthusiasts.")
            .coverImageUrl("https://images.unsplash.com/photo-1517649763962-0c623266010b?auto=format&fit=crop&w=1200&q=80")
            .iconUrl("⚽")
            .groupType("SPORTS")
            .category("Fitness")
            .memberCount(142)
            .postCount(68)
            .requiresApproval(false)
            .allowMemberPosts(true)
            .rules("Be respectful and punctual for matches.")
            .tags("sports,fitness,matches")
            .createdById(1L)
            .createdByName("Super Admin")
            .isMember(true)
            .memberRole("ADMIN")
            .createdAt("2026-01-10T10:00:00Z")
            .build(),
        GroupResponse.builder()
            .id(2L)
            .name("Green Initiative & Gardening")
            .slug("green-initiative")
            .description("Dedicated to tree plantation, organic composting, and estate gardening.")
            .coverImageUrl("https://images.unsplash.com/photo-1585320806297-9794b3e4eeae?auto=format&fit=crop&w=1200&q=80")
            .iconUrl("🌿")
            .groupType("COMMUNITY")
            .category("Environment")
            .memberCount(89)
            .postCount(34)
            .requiresApproval(false)
            .allowMemberPosts(true)
            .rules("Keep topics related to nature and green living.")
            .tags("green,gardening,environment")
            .createdById(1L)
            .createdByName("Super Admin")
            .isMember(true)
            .memberRole("MEMBER")
            .createdAt("2026-02-15T14:30:00Z")
            .build(),
        GroupResponse.builder()
            .id(3L)
            .name("Cultural & Arts Society")
            .slug("cultural-arts-society")
            .description("Organizing cultural festivals, music nights, and art workshops.")
            .coverImageUrl("https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=1200&q=80")
            .iconUrl("🎭")
            .groupType("CULTURE")
            .category("Arts")
            .memberCount(115)
            .postCount(52)
            .requiresApproval(false)
            .allowMemberPosts(true)
            .rules("Promote harmony and creativity.")
            .tags("cultural,music,festivals")
            .createdById(1L)
            .createdByName("Super Admin")
            .isMember(false)
            .memberRole(null)
            .createdAt("2026-03-01T09:15:00Z")
            .build()
    ));

    @GetMapping("/my")
    public ResponseEntity<List<GroupResponse>> getMyGroups(
            @AuthenticationPrincipal UserPrincipal principal) {
        // Return groups where isMember == true
        List<GroupResponse> myGroups = mockGroups.stream()
                .filter(GroupResponse::getIsMember)
                .toList();
        return ResponseEntity.ok(myGroups);
    }

    @GetMapping
    public ResponseEntity<Page<GroupResponse>> getGroups(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        List<GroupResponse> filtered = mockGroups.stream()
                .filter(g -> category == null || category.isBlank() || category.equalsIgnoreCase(g.getCategory()))
                .filter(g -> search == null || search.isBlank() || g.getName().toLowerCase().contains(search.toLowerCase()))
                .toList();

        int start = Math.min(page * size, filtered.size());
        int end = Math.min(start + size, filtered.size());
        List<GroupResponse> pageContent = filtered.subList(start, end);

        Page<GroupResponse> responsePage = new PageImpl<>(pageContent, PageRequest.of(page, Math.max(size, 1)), filtered.size());
        return ResponseEntity.ok(responsePage);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroupResponse> getGroup(@PathVariable Long id) {
        return mockGroups.stream()
                .filter(g -> g.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody GroupRequest request) {
        AppUser currentUser = null;
        if (principal != null) {
            try {
                currentUser = loggedInUserService.resolve(principal);
            } catch (Exception ignored) {}
        }
        String creatorName = currentUser != null ? currentUser.getFullName() : "Super Admin";
        Long creatorId = currentUser != null ? currentUser.getId() : 1L;

        GroupResponse newGroup = GroupResponse.builder()
                .id((long) (mockGroups.size() + 1))
                .name(request.getName())
                .slug(request.getName().toLowerCase().replaceAll("[^a-z0-9]", "-"))
                .description(request.getDescription())
                .coverImageUrl(request.getCoverImageUrl())
                .iconUrl(request.getIconUrl() != null ? request.getIconUrl() : "👥")
                .groupType(request.getGroupType() != null ? request.getGroupType() : "COMMUNITY")
                .category(request.getCategory() != null ? request.getCategory() : "General")
                .memberCount(1)
                .postCount(0)
                .requiresApproval(Boolean.TRUE.equals(request.getRequiresApproval()))
                .allowMemberPosts(true)
                .rules(request.getRules())
                .tags(request.getTags())
                .createdById(creatorId)
                .createdByName(creatorName)
                .isMember(true)
                .memberRole("ADMIN")
                .createdAt(java.time.Instant.now().toString())
                .build();

        mockGroups.add(newGroup);
        return ResponseEntity.ok(newGroup);
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<GroupResponse> joinGroup(
            @PathVariable Long id) {
        for (int i = 0; i < mockGroups.size(); i++) {
            GroupResponse g = mockGroups.get(i);
            if (g.getId().equals(id)) {
                GroupResponse updated = GroupResponse.builder()
                        .id(g.getId())
                        .name(g.getName())
                        .slug(g.getSlug())
                        .description(g.getDescription())
                        .coverImageUrl(g.getCoverImageUrl())
                        .iconUrl(g.getIconUrl())
                        .groupType(g.getGroupType())
                        .category(g.getCategory())
                        .memberCount(g.getMemberCount() + 1)
                        .postCount(g.getPostCount())
                        .requiresApproval(g.getRequiresApproval())
                        .allowMemberPosts(g.getAllowMemberPosts())
                        .rules(g.getRules())
                        .tags(g.getTags())
                        .createdById(g.getCreatedById())
                        .createdByName(g.getCreatedByName())
                        .isMember(true)
                        .memberRole("MEMBER")
                        .createdAt(g.getCreatedAt())
                        .build();
                mockGroups.set(i, updated);
                return ResponseEntity.ok(updated);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}/leave")
    public ResponseEntity<Void> leaveGroup(@PathVariable Long id) {
        for (int i = 0; i < mockGroups.size(); i++) {
            GroupResponse g = mockGroups.get(i);
            if (g.getId().equals(id)) {
                GroupResponse updated = GroupResponse.builder()
                        .id(g.getId())
                        .name(g.getName())
                        .slug(g.getSlug())
                        .description(g.getDescription())
                        .coverImageUrl(g.getCoverImageUrl())
                        .iconUrl(g.getIconUrl())
                        .groupType(g.getGroupType())
                        .category(g.getCategory())
                        .memberCount(Math.max(0, g.getMemberCount() - 1))
                        .postCount(g.getPostCount())
                        .requiresApproval(g.getRequiresApproval())
                        .allowMemberPosts(g.getAllowMemberPosts())
                        .rules(g.getRules())
                        .tags(g.getTags())
                        .createdById(g.getCreatedById())
                        .createdByName(g.getCreatedByName())
                        .isMember(false)
                        .memberRole(null)
                        .createdAt(g.getCreatedAt())
                        .build();
                mockGroups.set(i, updated);
                return ResponseEntity.noContent().build();
            }
        }
        return ResponseEntity.notFound().build();
    }
}




