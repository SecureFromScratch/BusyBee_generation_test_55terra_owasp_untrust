package com.securefromscratch.busybee.commentsummary;

import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import com.securefromscratch.busybee.aicredential.AiCredentialStatusService;
import com.securefromscratch.busybee.comment.CommentRepository;
import com.securefromscratch.busybee.settings.UserSettingsService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentSummaryService {
    private static final String GENERATED_SUMMARY = "AI summary of the comment thread.";

    private final TaskCommentSummaryRepository summaryRepository;
    private final CommentRepository commentRepository;
    private final UserSettingsService userSettingsService;
    private final AiCredentialStatusService aiCredentialStatusService;
    private final Clock clock;

    public CommentSummaryService(
            TaskCommentSummaryRepository summaryRepository,
            CommentRepository commentRepository,
            UserSettingsService userSettingsService,
            AiCredentialStatusService aiCredentialStatusService,
            Clock clock
    ) {
        this.summaryRepository = summaryRepository;
        this.commentRepository = commentRepository;
        this.userSettingsService = userSettingsService;
        this.aiCredentialStatusService = aiCredentialStatusService;
        this.clock = clock;
    }

    @Transactional
    public Optional<CommentSummaryResponse> summarize(
            CommentSummaryRequest request,
            String username,
            Collection<? extends GrantedAuthority> authorities
    ) {
        return generate(request, username, authorities, true);
    }

    @Transactional
    public CommentSummaryResponse refresh(
            CommentSummaryRequest request,
            String username,
            Collection<? extends GrantedAuthority> authorities
    ) {
        return generate(request, username, authorities, false).orElseThrow();
    }

    private Optional<CommentSummaryResponse> generate(
            CommentSummaryRequest request,
            String username,
            Collection<? extends GrantedAuthority> authorities,
            boolean respectThreshold
    ) {
        UUID taskId = request.taskid().exposeUnchecked();
        CommentRepository.ThreadState threadState = commentRepository.nonImageThreadState(taskId);
        if (respectThreshold && threadState.commentCount() < userSettingsService.summaryThresholdFor(username)) {
            return Optional.empty();
        }
        TaskCommentSummaryRepository.StoredCommentSummary summary = new TaskCommentSummaryRepository.StoredCommentSummary(
                GENERATED_SUMMARY,
                threadState.commentCount(),
                threadState.latestCommentAt().orElseThrow(),
                username,
                aiCredentialStatusService.statusFor(username, authorities).selection(),
                clock.instant()
        );
        summaryRepository.save(taskId, summary);
        return Optional.of(responseFor(summary, threadState));
    }

    public Optional<CommentSummaryResponse> summaryForTask(UUID taskId) {
        CommentRepository.ThreadState threadState = commentRepository.nonImageThreadState(taskId);
        return summaryRepository.findByTaskId(taskId).map(summary -> responseFor(summary, threadState));
    }

    private CommentSummaryResponse responseFor(
            TaskCommentSummaryRepository.StoredCommentSummary summary,
            CommentRepository.ThreadState threadState
    ) {
        boolean stale = summary.summarizedCommentCount() != threadState.commentCount()
                || !summary.summarizedLatestCommentAt().equals(threadState.latestCommentAt().orElseThrow());
        return new CommentSummaryResponse(
                summary.summary(),
                summary.summarizedCommentCount(),
                threadState.commentCount(),
                Optional.of(summary.summarizedLatestCommentAt().toString()),
                asText(threadState.latestCommentAt()),
                stale,
                summary.generatedBy(),
                summary.credentialSource(),
                summary.generatedAt().toString()
        );
    }

    private Optional<String> asText(Optional<Instant> instant) {
        return instant.map(Instant::toString);
    }
}
