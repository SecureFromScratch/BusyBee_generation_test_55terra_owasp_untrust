package com.securefromscratch.busybee.commentsummary;

import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class CommentSummaryController {
    private final CommentSummaryService commentSummaryService;

    public CommentSummaryController(CommentSummaryService commentSummaryService) {
        this.commentSummaryService = commentSummaryService;
    }

    @PostMapping("/ai/task/comment-summary")
    @PreAuthorize("hasRole('USER')")
    public Optional<CommentSummaryResponse> summarize(
            @RequestBody CommentSummaryRequest request,
            Authentication authentication
    ) {
        return commentSummaryService.summarize(request, authentication.getName(), authentication.getAuthorities());
    }

    @PostMapping("/ai/task/comment-summary/refresh")
    @PreAuthorize("hasRole('USER')")
    public CommentSummaryResponse refresh(
            @RequestBody CommentSummaryRequest request,
            Authentication authentication
    ) {
        return commentSummaryService.refresh(request, authentication.getName(), authentication.getAuthorities());
    }
}
