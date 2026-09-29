package com.manacommunity.api.controller;

import com.manacommunity.api.email.*;
import com.manacommunity.api.service.*;
import com.manacommunity.common.enums.*;
import com.manacommunity.common.model.Community;
import com.manacommunity.api.dto.EngagementBadgeDto;
import com.manacommunity.api.dto.EngagementScoreResponse;
import com.manacommunity.api.dto.TrendingResponse;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.api.user.service.LoggedInUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/engagement")
@RequiredArgsConstructor
public class EngagementController {

    private final LoggedInUserService loggedInUserService;

    @GetMapping("/trending")
    public ResponseEntity<List<TrendingResponse>> getTrending(
            @RequestParam(defaultValue = "10") int limit) {
        List<TrendingResponse> trendingList = List.of(
            TrendingResponse.builder().id(1L).topic("#CommunitySports").topicType("HASHTAG").postCount(45).engagementCount(280).score(98.5).build(),
            TrendingResponse.builder().id(2L).topic("#AnnualTournament2026").topicType("EVENT").postCount(38).engagementCount(210).score(92.0).build(),
            TrendingResponse.builder().id(3L).topic("#GreenCommunityDrive").topicType("ANNOUNCEMENT").postCount(29).engagementCount(175).score(87.4).build(),
            TrendingResponse.builder().id(4L).topic("#CulturalFestival").topicType("EVENT").postCount(24).engagementCount(140).score(81.2).build(),
            TrendingResponse.builder().id(5L).topic("#MaintenanceAlerts").topicType("ANNOUNCEMENT").postCount(19).engagementCount(115).score(76.0).build(),
            TrendingResponse.builder().id(6L).topic("#BloodDonationCamp").topicType("EVENT").postCount(16).engagementCount(95).score(71.5).build(),
            TrendingResponse.builder().id(7L).topic("#YouthCricketLeague").topicType("SPORTS").postCount(14).engagementCount(88).score(68.0).build(),
            TrendingResponse.builder().id(8L).topic("#ResidentSafety").topicType("ANNOUNCEMENT").postCount(12).engagementCount(72).score(63.5).build()
        );
        int safeLimit = Math.min(Math.max(limit, 1), trendingList.size());
        return ResponseEntity.ok(trendingList.subList(0, safeLimit));
    }

    @GetMapping("/score")
    public ResponseEntity<EngagementScoreResponse> getMyScore(
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser currentUser = null;
        if (principal != null) {
            try {
                currentUser = loggedInUserService.resolve(principal);
            } catch (Exception ignored) {}
        }
        String name = currentUser != null ? currentUser.getFullName() : "Super Admin";
        Long userId = currentUser != null ? currentUser.getId() : 1L;
        String pic = currentUser != null ? currentUser.getProfilePicUrl() : null;

        List<EngagementBadgeDto> badges = List.of(
            EngagementBadgeDto.builder().id(1L).badgeType("SUPER_STAR").title("Community Champion").description("Top contributor in community events").icon("⭐").pointsValue(100).earnedAt("2026-07-01").build(),
            EngagementBadgeDto.builder().id(2L).badgeType("ACTIVE_POSTER").title("Super Poster").description("Created more than 20 community posts").icon("📝").pointsValue(50).earnedAt("2026-07-15").build()
        );

        EngagementScoreResponse response = EngagementScoreResponse.builder()
                .userId(userId)
                .userName(name)
                .profilePicUrl(pic)
                .totalPoints(450)
                .level(5)
                .currentStreak(12)
                .postsCount(28)
                .commentsCount(64)
                .reactionsReceived(185)
                .helpfulCount(42)
                .volunteerPoints(120)
                .rankPosition(1)
                .badges(badges)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<EngagementScoreResponse>> getLeaderboard(
            @RequestParam(defaultValue = "20") int limit) {
        List<EngagementBadgeDto> defaultBadges = List.of(
            EngagementBadgeDto.builder().id(1L).badgeType("SUPER_STAR").title("Community Champion").pointsValue(100).build()
        );

        List<EngagementScoreResponse> leaderboard = List.of(
            EngagementScoreResponse.builder().userId(1L).userName("Super Admin").totalPoints(950).level(10).currentStreak(25).postsCount(45).commentsCount(120).reactionsReceived(340).helpfulCount(88).volunteerPoints(250).rankPosition(1).badges(defaultBadges).build(),
            EngagementScoreResponse.builder().userId(2L).userName("Alex Johnson").totalPoints(820).level(8).currentStreak(18).postsCount(36).commentsCount(94).reactionsReceived(280).helpfulCount(65).volunteerPoints(180).rankPosition(2).badges(defaultBadges).build(),
            EngagementScoreResponse.builder().userId(3L).userName("Priya Sharma").totalPoints(740).level(7).currentStreak(14).postsCount(30).commentsCount(82).reactionsReceived(210).helpfulCount(54).volunteerPoints(140).rankPosition(3).badges(defaultBadges).build(),
            EngagementScoreResponse.builder().userId(4L).userName("David Miller").totalPoints(680).level(6).currentStreak(10).postsCount(25).commentsCount(70).reactionsReceived(190).helpfulCount(45).volunteerPoints(110).rankPosition(4).badges(defaultBadges).build(),
            EngagementScoreResponse.builder().userId(5L).userName("Sneha Patel").totalPoints(590).level(5).currentStreak(8).postsCount(20).commentsCount(55).reactionsReceived(150).helpfulCount(38).volunteerPoints(90).rankPosition(5).badges(defaultBadges).build()
        );

        int safeLimit = Math.min(Math.max(limit, 1), leaderboard.size());
        return ResponseEntity.ok(leaderboard.subList(0, safeLimit));
    }
}




