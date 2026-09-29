package com.manacommunity.api.dto.scheduler;

import com.manacommunity.common.enums.*;
import java.util.List;

public record GroupResponse(
    Long                       groupId,
    String                     groupName,
    List<StandingResponse>     standings,
    List<MatchResponse>        matches
) {}

