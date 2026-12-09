package com.nexus.backend.phishing.engine;

import com.nexus.backend.phishing.model.MessageFeatures;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MessageFeatureExtractor {

    private static final Pattern URL_PATTERN = Pattern.compile(
            "(?i)\\b((?:https?://|www\\d{0,3}[.]|[a-z0-9.\\-]+[.][a-z]{2,4}/)(?:[^\\s()<>]+|\\((?:[^\\s()<>]+|(\\([^\\s()<>]+\\)))*\\))+(?:\\((?:[^\\s()<>]+|(\\([^\\s()<>]+\\)))*\\)|[^\\s`!()\\[\\]{};:'\".,<>?«»“”‘’]))"
    );

    private static final List<String> URGENCY_TERMS = List.of(
            "urgent", "immediately", "act now", "final warning", "expires today",
            "within 24 hours", "right now", "asap", "hurry", "instant action"
    );

    private static final List<String> THREAT_TERMS = List.of(
            "suspended", "suspend", "blocked", "block", "legal action", "security breach",
            "unauthorized access", "compromised", "terminated", "penalty", "lawsuit", "locked"
    );

    private static final List<String> CREDENTIAL_TERMS = List.of(
            "password", "otp", "one-time password", "pin", "cvv", "credentials",
            "login credentials", "passcode", "secret code", "verification code"
    );

    private static final List<String> FINANCIAL_TERMS = List.of(
            "bank account", "wire transfer", "money transfer", "payment failed", "update card",
            "credit card", "debit card", "upi", "wallet", "refund", "invoice", "crypto", "bitcoin"
    );

    private static final List<String> REWARD_TERMS = List.of(
            "prize", "lottery", "winner", "free gift", "cashback", "bonus",
            "congratulations", "selected for", "claim your", "claim now"
    );

    private static final List<String> IMPERSONATION_TERMS = List.of(
            "bank", "paypal", "amazon", "netflix", "microsoft", "apple", "google",
            "fedex", "dhl", "ups", "postal service", "tax office", "irs", "security team", "helpdesk"
    );

    public MessageFeatures extractFeatures(String rawText) {
        MessageFeatures features = new MessageFeatures();
        features.setRawText(rawText);

        if (rawText == null || rawText.trim().isEmpty()) {
            return features;
        }

        String lower = rawText.toLowerCase();
        features.setNormalizedText(lower);

        // 1. Safe URL Extraction (Text regex only; never opens network connection)
        List<String> urls = new ArrayList<>();
        Matcher urlMatcher = URL_PATTERN.matcher(rawText);
        while (urlMatcher.find()) {
            urls.add(urlMatcher.group());
        }
        features.setExtractedUrls(urls);

        // 2. Keyword Classification
        features.setUrgencyKeywords(findMatches(lower, URGENCY_TERMS));
        features.setThreatKeywords(findMatches(lower, THREAT_TERMS));
        features.setCredentialKeywords(findMatches(lower, CREDENTIAL_TERMS));
        features.setFinancialKeywords(findMatches(lower, FINANCIAL_TERMS));
        features.setRewardKeywords(findMatches(lower, REWARD_TERMS));
        features.setImpersonationKeywords(findMatches(lower, IMPERSONATION_TERMS));

        // 3. Formatting & Structural Anomalies
        features.setHasExcessivePunctuation(rawText.contains("!!") || rawText.contains("??") || rawText.contains("$$"));
        features.setHasUppercaseUrgency(rawText.contains("URGENT") || rawText.contains("IMMEDIATELY") || rawText.contains("WARNING"));

        return features;
    }

    private List<String> findMatches(String text, List<String> vocabulary) {
        List<String> matched = new ArrayList<>();
        for (String term : vocabulary) {
            if (text.contains(term)) {
                matched.add(term);
            }
        }
        return matched;
    }
}
