package com.securefromscratch.busybee.comment;

import java.util.List;

public record CommentResponse(
        String commentid,
        String text,
        String image,
        String imageFilename,
        String attachment,
        String attachmentFilename,
        int indent,
        String createdBy,
        String createdOn,
        List<Object> linkPreviews
) {
}
