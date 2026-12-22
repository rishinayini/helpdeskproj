package com.company.helpdesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CommentRequest(
        @NotNull(message = "userId is required") Long userId,
        @NotBlank(message = "Comment cannot be blank") String comment
) {}
