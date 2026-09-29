package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
import java.time.LocalDateTime;

public record CommentResponse(
    Long id,
    Long postId,
    String content,
    Long authorId,
    String authorName,
    String authorAvatar,
    String authorRole,
    LocalDateTime createdAt
) {}

