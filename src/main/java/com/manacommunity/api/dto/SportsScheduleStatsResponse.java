package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
public record SportsScheduleStatsResponse(
        long totalGames,
        long liveNow,
        long upcoming,
        long completed
) {}

