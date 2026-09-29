package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngagementScoreResponse {
    private Long userId;
    private String userName;
    private String profilePicUrl;
    private Integer totalPoints;
    private Integer level;
    private Integer currentStreak;
    private Integer postsCount;
    private Integer commentsCount;
    private Integer reactionsReceived;
    private Integer helpfulCount;
    private Integer volunteerPoints;
    private Integer rankPosition;
    private List<EngagementBadgeDto> badges;
}

