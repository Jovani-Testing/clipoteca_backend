package com.clipoteca.video;

import java.time.Instant;
import java.util.UUID;

public record VideoResponse(
        UUID id,
        String title,
        String url,
        String videoId,
        String thumbnailUrl,
        String note,
        UUID categoryId,
        String categoryName,
        Instant createdAt
) {
    public static VideoResponse from(Video v) {
        return new VideoResponse(
                v.getId(),
                v.getTitle(),
                v.getUrl(),
                v.getVideoId(),
                v.getThumbnailUrl(),
                v.getNote(),
                v.getCategory().getId(),
                v.getCategory().getName(),
                v.getCreatedAt()
        );
    }
}
