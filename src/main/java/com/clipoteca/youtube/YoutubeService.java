package com.clipoteca.youtube;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Service
public class YoutubeService {

    private final RestClient restClient;
    private final String apiKey;

    public YoutubeService(
            @Value("${clipoteca.youtube.base-url}") String baseUrl,
            @Value("${clipoteca.youtube.api-key}") String apiKey
    ) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public YoutubeSearchResponse search(String q, String order) {
        if (!StringUtils.hasText(q)) {
            throw new ResponseStatusException(BAD_REQUEST, "Missing query q");
        }
        if (!StringUtils.hasText(apiKey)) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "YouTube API key not configured");
        }

        String normalizedOrder = normalizeOrder(order);

        try {
            Map<String, Object> body = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("part", "snippet")
                            .queryParam("type", "video")
                            .queryParam("maxResults", 12)
                            .queryParam("q", q)
                            .queryParam("order", normalizedOrder)
                            .queryParam("key", apiKey)
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(Map.class);

            return mapToResponse(body);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Failed to call YouTube API");
        }
    }

    private String normalizeOrder(String order) {
        if (!StringUtils.hasText(order)) {
            return "relevance";
        }

        String o = order.trim().toLowerCase();
        return switch (o) {
            case "relevance" -> "relevance";
            case "viewcount", "views", "most_viewed" -> "viewCount";
            default -> "relevance";
        };
    }

    private YoutubeSearchResponse mapToResponse(Map<String, Object> root) {
        if (root == null) {
            return new YoutubeSearchResponse(List.of());
        }

        Object itemsObj = root.get("items");
        if (!(itemsObj instanceof List<?> itemsRaw)) {
            return new YoutubeSearchResponse(List.of());
        }

        List<YoutubeVideoItem> items = new ArrayList<>();

        for (Object itemObj : itemsRaw) {
            if (!(itemObj instanceof Map<?, ?> item)) {
                continue;
            }

            String videoId = null;
            Object idObj = item.get("id");
            if (idObj instanceof Map<?, ?> idMap) {
                Object vid = idMap.get("videoId");
                if (vid != null) videoId = String.valueOf(vid);
            }

            Object snippetObj = item.get("snippet");
            if (!(snippetObj instanceof Map<?, ?> snippet)) {
                continue;
            }

            Object titleObj = snippet.get("title");
            String title = titleObj != null ? String.valueOf(titleObj) : null;

            String thumb = null;
            Object thumbsObj = snippet.get("thumbnails");
            if (thumbsObj instanceof Map<?, ?> thumbs) {
                thumb = pickThumb(thumbs);
            }

            if (videoId != null && title != null && thumb != null) {
                items.add(new YoutubeVideoItem(videoId, title, thumb));
            }
        }

        return new YoutubeSearchResponse(items);
    }

    private String pickThumb(Map<?, ?> thumbs) {
        Map<String, Object> preferredOrder = new HashMap<>();
        // just used to define order; values unused
        preferredOrder.put("high", null);
        preferredOrder.put("medium", null);
        preferredOrder.put("default", null);

        for (String key : preferredOrder.keySet()) {
            Object t = thumbs.get(key);
            if (t instanceof Map<?, ?> tMap) {
                Object url = tMap.get("url");
                if (url != null) return String.valueOf(url);
            }
        }
        return null;
    }
}
