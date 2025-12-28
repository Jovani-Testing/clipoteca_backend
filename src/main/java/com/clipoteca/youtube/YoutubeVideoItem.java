package com.clipoteca.youtube;

public record YoutubeVideoItem(
        String videoId,
        String title,
        String thumbnailUrl
) {
}
