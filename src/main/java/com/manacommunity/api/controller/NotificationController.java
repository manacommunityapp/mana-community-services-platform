package com.manacommunity.api.controller;

import com.manacommunity.api.email.*;
import com.manacommunity.api.service.*;
import com.manacommunity.common.enums.*;
import com.manacommunity.api.dto.MarkReadRequest;
import com.manacommunity.api.dto.NotificationCountResponse;
import com.manacommunity.api.dto.NotificationResponse;
import com.manacommunity.api.service.NotificationManagementService;
import com.manacommunity.common.user.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST endpoints for the user-facing notification inbox.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationManagementService notificationService;

    /** GET /api/notifications — paginated notification feed for the logged-in user. */
    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getNotifications(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ResponseEntity.ok(notificationService.getUserNotifications(principal.getId(), Math.max(page, 0), safeSize));
    }

    /** GET /api/notifications/count — unread badge count. */
    @GetMapping("/count")
    public ResponseEntity<NotificationCountResponse> getCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(notificationService.getUnreadCount(principal.getId()));
    }

    /** POST /api/notifications/mark-read — batch mark as read. */
    @PostMapping("/mark-read")
    public ResponseEntity<Map<String, Object>> markRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody MarkReadRequest request) {
        int updated = notificationService.markAsRead(principal.getId(), request.notificationIds());
        return ResponseEntity.ok(Map.of("updated", updated));
    }

    /** POST /api/notifications/mark-all-read — mark all as read. */
    @PostMapping("/mark-all-read")
    public ResponseEntity<Map<String, Object>> markAllRead(
            @AuthenticationPrincipal UserPrincipal principal) {
        int updated = notificationService.markAllAsRead(principal.getId());
        return ResponseEntity.ok(Map.of("updated", updated));
    }

    /** DELETE /api/notifications/{id} — dismiss single notification. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> dismiss(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        notificationService.dismiss(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }

    /** POST /api/notifications/dismiss-all — dismiss all. */
    @PostMapping("/dismiss-all")
    public ResponseEntity<Map<String, Object>> dismissAll(
            @AuthenticationPrincipal UserPrincipal principal) {
        int dismissed = notificationService.dismissAll(principal.getId());
        return ResponseEntity.ok(Map.of("dismissed", dismissed));
    }

    /** GET /api/notifications/analytics — engagement metrics for admin dashboards. */
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> analytics(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(value = "days", defaultValue = "30") int days) {
        Long communityId = principal.getCommunityId();
        boolean isSuperAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority()));
        return ResponseEntity.ok(notificationService.getAnalytics(
                isSuperAdmin ? null : communityId, Math.min(Math.max(days, 1), 365)));
    }
}



