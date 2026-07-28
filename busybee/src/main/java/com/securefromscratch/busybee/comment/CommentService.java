package com.securefromscratch.busybee.comment;

import java.time.Clock;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.securefromscratch.busybee.file.FileStorageService;
import com.securefromscratch.busybee.file.StoredUpload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final FileStorageService fileStorageService;
    private final Clock clock;

    public CommentService(CommentRepository commentRepository, FileStorageService fileStorageService, Clock clock) {
        this.commentRepository = commentRepository;
        this.fileStorageService = fileStorageService;
        this.clock = clock;
    }

    @Transactional
    public CommentCreateResponse create(CommentFieldsRequest request, Optional<MultipartFile> file, String createdBy)
            throws IOException {
        UUID taskId = request.taskid().exposeUnchecked();
        UUID commentId = UUID.randomUUID();
        int indent = request.commentid()
                .map(parentCommentId -> commentRepository.indentForParent(taskId, parentCommentId.exposeUnchecked()))
                .orElse(0);
        commentRepository.create(new CommentRepository.NewComment(
                commentId,
                taskId,
                request.commentid().map(parentCommentId -> parentCommentId.exposeUnchecked()),
                request.text().exposeUnchecked(),
                indent,
                createdBy,
                clock.instant()
        ));
        if (file.isPresent()) {
            StoredUpload upload = fileStorageService.store(file.get());
            commentRepository.attachFile(commentId, new CommentRepository.StoredCommentFile(
                    upload.fileId(),
                    upload.originalFilename(),
                    upload.image()
            ));
        }
        return new CommentCreateResponse(commentId.toString());
    }

    public List<CommentResponse> findByTaskId(UUID taskId) {
        return commentRepository.findByTaskId(taskId).stream().map(comment -> new CommentResponse(
                comment.commentId().toString(),
                comment.text(),
                comment.image(),
                comment.imageFilename(),
                comment.attachment(),
                comment.attachmentFilename(),
                comment.indent(),
                comment.createdBy(),
                comment.createdOn().toString(),
                List.of()
        )).toList();
    }
}
