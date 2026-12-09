package com.nexus.backend.engine.url;

import com.nexus.backend.engine.url.model.UrlFeatures;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class UrlFeatureExtractor {

    private static final Pattern IPV4_PATTERN = Pattern.compile("^(\\d{1,3}\\.){3}\\d{1,3}$");
    private static final List<String> KNOWN_KEYWORDS = List.of(
            "login", "signin", "verify", "verification", "account", "password",
            "secure", "update", "banking", "wallet", "free", "prize", "winner",
            "credential", "admin", "recover", "authenticate"
    );

    /**
     * Extracts deep heuristic and structural features from an untrusted URL string.
     * Operates purely offline without DNS resolution or network sockets.
     */
    public UrlFeatures extractFeatures(String rawUrl) {
        UrlFeatures features = new UrlFeatures();
        features.setRawUrl(rawUrl);

        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            features.setMalformed(true);
            return features;
        }

        String trimmed = rawUrl.trim();
        features.setUrlLength(trimmed.length());

        // Parse RFC 3986 URI safely
        URI uri;
        try {
            String parseable = trimmed;
            if (!trimmed.toLowerCase().startsWith("http://") && !trimmed.toLowerCase().startsWith("https://") && !trimmed.contains("://")) {
                parseable = "http://" + trimmed;
            }
            uri = new URI(parseable);
        } catch (Exception e) {
            features.setMalformed(true);
            return features;
        }

        String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "";
        String host = uri.getHost() != null ? uri.getHost().toLowerCase() : "";
        String path = uri.getPath() != null ? uri.getPath().toLowerCase() : "";
        String query = uri.getQuery() != null ? uri.getQuery().toLowerCase() : "";
        String userInfo = uri.getUserInfo();
        int port = uri.getPort();

        features.setNormalizedUrl(uri.toString());
        features.setScheme(scheme);
        features.setHost(host);
        features.setPath(path);
        features.setQuery(query);
        features.setUserInfo(userInfo);
        features.setPort(port);
        features.setHostLength(host.length());
        features.setPathLength(path.length());

        // Protocol Analysis
        features.setHttps("https".equals(scheme));
        features.setHttp("http".equals(scheme));

        // Host and IP Analysis
        boolean isIp = (IPV4_PATTERN.matcher(host).matches()) || (trimmed.matches(".*\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}.*"));
        features.setIpAddress(isIp);

        // Subdomain Depth Analysis
        if (!host.isEmpty() && !isIp) {
            String[] parts = host.split("\\.");
            features.setSubdomainCount(Math.max(0, parts.length - 2));
            if (parts.length > 0) {
                features.setTld("." + parts[parts.length - 1]);
            }
        }

        // Port Analysis (Standard Web Ports are 80, 443, or unspecified -1)
        if (port != -1 && port != 80 && port != 443) {
            features.setHasNonStandardPort(true);
        }

        // Character & Evasion Patterns
        features.setHasAtSymbol(trimmed.contains("@") || userInfo != null);
        features.setHasPercentEncoding(trimmed.contains("%"));

        // Query Parameter Count
        if (!query.isEmpty()) {
            String[] params = query.split("&");
            features.setQueryParamCount(params.length);
        }

        // Phishing Keyword Matching
        List<String> matched = new ArrayList<>();
        String fullTarget = (host + "/" + path + "?" + query).toLowerCase();
        for (String keyword : KNOWN_KEYWORDS) {
            if (fullTarget.contains(keyword)) {
                matched.add(keyword);
            }
        }
        features.setMatchedKeywords(matched);

        return features;
    }
}
