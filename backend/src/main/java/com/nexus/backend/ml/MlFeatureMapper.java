package com.nexus.backend.ml;

import com.nexus.backend.engine.url.model.UrlFeatures;
import com.nexus.backend.ml.model.MlRiskFeatures;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Deterministic mapper converting UrlFeatures into an MlRiskFeatures numeric payload.
 */
@Component
public class MlFeatureMapper {

    private static final Set<String> SUSPICIOUS_TLDS = Set.of(
            ".xyz", ".top", ".tk", ".ml", ".ga", ".cf", ".gq",
            ".buzz", ".fit", ".icu", ".work", ".cn", ".rest", ".live"
    );

    private static final String SPECIAL_CHARACTERS = "_@?=&%~+!$*;";

    public MlRiskFeatures map(UrlFeatures features) {
        if (features == null) {
            return new MlRiskFeatures();
        }

        String raw = features.getRawUrl() != null ? features.getRawUrl() : "";
        int dotCount = 0;
        int hyphenCount = 0;
        int specialCharCount = 0;
        int digitCount = 0;

        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '.') dotCount++;
            if (c == '-') hyphenCount++;
            if (Character.isDigit(c)) digitCount++;
            if (SPECIAL_CHARACTERS.indexOf(c) >= 0) specialCharCount++;
        }

        int queryLength = features.getQuery() != null ? features.getQuery().length() : 0;
        String tld = features.getTld() != null ? features.getTld().toLowerCase() : "";
        int hasSuspiciousTld = (tld.length() > 1 && SUSPICIOUS_TLDS.contains(tld)) ? 1 : 0;
        int keywordCount = features.getMatchedKeywords() != null ? features.getMatchedKeywords().size() : 0;

        return new MlRiskFeatures(
                features.getUrlLength(),
                features.getHostLength(),
                features.getPathLength(),
                queryLength,
                dotCount,
                features.getSubdomainCount(),
                hyphenCount,
                specialCharCount,
                digitCount,
                features.isIpAddress() ? 1 : 0,
                features.isHttps() ? 1 : 0,
                features.getQueryParamCount(),
                features.isHasAtSymbol() ? 1 : 0,
                features.isHasPercentEncoding() ? 1 : 0,
                keywordCount,
                hasSuspiciousTld,
                features.isHasNonStandardPort() ? 1 : 0
        );
    }
}
