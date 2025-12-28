package com.clipoteca.youtube;

import java.util.List;

public record YoutubeSearchResponse(
        List<YoutubeVideoItem> items
) {
}
