package com.manacommunity.api.dto.scheduler;

import com.manacommunity.common.enums.*;
public record StandingResponse(
    int     position,
    Long    teamId,
    String  teamName,
    String  teamColor,
    int     played,
    int     won,
    int     lost,
    int     drawn,
    int     points,
    double  netRunRate,
    boolean qualified
) {}

