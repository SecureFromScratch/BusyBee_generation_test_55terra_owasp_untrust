package com.securefromscratch.busybee.comment;

import java.io.IOException;
import java.security.Principal;
import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@PreAuthorize("denyAll()")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping(path = "/comment", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('USER')")
    public CommentCreateResponse create(
            @RequestPart("commentFields") CommentFieldsRequest request,
            @RequestPart(value = "file", required = false) Optional<MultipartFile> file,
            Principal principal
    ) throws IOException {
        return commentService.create(request, file, principal.getName());
    }
}
