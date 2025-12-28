package com.clipoteca.video;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

public final class YoutubeUrlParser {

    private YoutubeUrlParser() {
    }

    public static Optional<String> tryExtractVideoId(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost() != null ? uri.getHost().toLowerCase() : "";

            if (host.endsWith("youtu.be")) {
                String path = uri.getPath();
                if (path == null || path.isBlank() || path.equals("/")) {
                    return Optional.empty();
                }
                return Optional.of(path.replace("/", ""));
            }

            if (host.contains("youtube.com")) {
                String path = uri.getPath() != null ? uri.getPath() : "";

                if (path.startsWith("/shorts/")) {
                    String id = path.substring("/shorts/".length());
                    int slash = id.indexOf('/');
                    if (slash >= 0) id = id.substring(0, slash);
                    return id.isBlank() ? Optional.empty() : Optional.of(id);
                }

                String query = uri.getQuery();
                if (query == null || query.isBlank()) {
                    return Optional.empty();
                }

                return Arrays.stream(query.split("&"))
                        .map(kv -> kv.split("=", 2))
                        .filter(parts -> parts.length == 2)
                        .filter(parts -> parts[0].equals("v"))
                        .map(parts -> URLDecoder.decode(parts[1], StandardCharsets.UTF_8))
                        .findFirst();
            }

            return Optional.empty();
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
