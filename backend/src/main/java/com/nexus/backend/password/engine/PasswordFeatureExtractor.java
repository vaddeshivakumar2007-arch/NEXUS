package com.nexus.backend.password.engine;

import com.nexus.backend.password.model.PasswordFeatures;
import com.nexus.backend.password.model.UserSecurityContext;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * High-performance, stateless feature extractor that analyzes structural password characteristics.
 * Operates purely in-memory with zero persistence or logging.
 */
@Component
public class PasswordFeatureExtractor {

    // Regex to detect 3 or more consecutive identical characters (e.g., "aaa", "1111")
    private static final Pattern REPEATED_CHAR_PATTERN = Pattern.compile("(.)\\1{2,}");

    // Standard QWERTY keyboard rows and numeric sequences (both forward and reverse)
    private static final List<String> KEYBOARD_ROWS = List.of(
            "1234567890",
            "0987654321",
            "qwertyuiop",
            "poiuytrewq",
            "asdfghjkl",
            "lkjhgfdsa",
            "zxcvbnm",
            "mnbvcxz",
            "qazwsxedcrfvtgbyhnujmikolp"
    );

    // Common passwords, root words, and default credentials
    private static final Set<String> COMMON_PASSWORDS = Set.of(
            "password", "passcode", "admin", "administrator", "welcome", "login",
            "secret", "default", "iloveyou", "monkey", "dragon", "football",
            "baseball", "princess", "master", "sunshine", "trustno1", "letmein",
            "nexus", "shadow", "superman", "starwars", "access", "changeme",
            "oracle", "cisco", "jordan", "chelsea", "liverpool", "arsenal",
            "charlie", "thomas", "robert", "daniel", "william", "michael",
            "jessica", "ashley", "amanda", "jennifer", "donald", "hunter",
            "ranger", "killer", "buster", "root", "guest", "test", "testing",
            "security", "hacker", "system", "123456", "12345678", "123456789",
            "qwerty", "abc123"
    );

    /**
     * Extracts all structural and pattern features from the provided password.
     */
    public PasswordFeatures extractFeatures(String password, UserSecurityContext userContext) {
        if (password == null) {
            return new PasswordFeatures(0, 0, 0, 0, 0, 0, 0,
                    Collections.emptyList(), Collections.emptyList(),
                    Collections.emptyList(), Collections.emptyList(),
                    Collections.emptyList(), "");
        }

        int length = password.length();
        int uppercaseCount = 0;
        int lowercaseCount = 0;
        int digitCount = 0;
        int specialCount = 0;
        Set<Character> uniqueChars = new HashSet<>();

        for (int i = 0; i < length; i++) {
            char c = password.charAt(i);
            uniqueChars.add(c);
            if (Character.isUpperCase(c)) {
                uppercaseCount++;
            } else if (Character.isLowerCase(c)) {
                lowercaseCount++;
            } else if (Character.isDigit(c)) {
                digitCount++;
            } else {
                specialCount++;
            }
        }

        int distinctTypesCount = 0;
        if (uppercaseCount > 0) distinctTypesCount++;
        if (lowercaseCount > 0) distinctTypesCount++;
        if (digitCount > 0) distinctTypesCount++;
        if (specialCount > 0) distinctTypesCount++;

        // 1. Detect consecutive repeated characters
        List<String> repeatedSequences = extractRepeatedSequences(password);

        // 2. Detect sequential patterns (numeric, alphabetical, keyboard)
        List<String> sequentialPatterns = extractSequentialPatterns(password);

        // 3. Normalize leetspeak substitutions
        String normalizedLeetspeak = normalizeLeetspeak(password);

        // 4. Detect common patterns in raw and normalized forms
        List<String> matchedCommonPatterns = new ArrayList<>();
        List<String> detectedSubstitutions = new ArrayList<>();
        detectCommonPatternsAndSubstitutions(password, normalizedLeetspeak, matchedCommonPatterns, detectedSubstitutions);

        // 5. Detect personal information matches
        List<String> personalInfoMatches = extractPersonalInfoMatches(password, userContext);

        return new PasswordFeatures(
                length,
                uppercaseCount,
                lowercaseCount,
                digitCount,
                specialCount,
                uniqueChars.size(),
                distinctTypesCount,
                repeatedSequences,
                sequentialPatterns,
                matchedCommonPatterns,
                detectedSubstitutions,
                personalInfoMatches,
                normalizedLeetspeak
        );
    }

    private List<String> extractRepeatedSequences(String password) {
        List<String> repeats = new ArrayList<>();
        Matcher matcher = REPEATED_CHAR_PATTERN.matcher(password);
        while (matcher.find()) {
            repeats.add(matcher.group());
        }
        return repeats;
    }

    private List<String> extractSequentialPatterns(String password) {
        List<String> sequences = new ArrayList<>();
        String lower = password.toLowerCase();

        // Check alphabetical and numerical incremental sequences (e.g. "abc", "321") of length >= 3
        for (int i = 0; i <= lower.length() - 3; i++) {
            char c1 = lower.charAt(i);
            char c2 = lower.charAt(i + 1);
            char c3 = lower.charAt(i + 2);

            if (Character.isLetter(c1) && Character.isLetter(c2) && Character.isLetter(c3)) {
                if (c2 == c1 + 1 && c3 == c2 + 1) {
                    sequences.add(lower.substring(i, Math.min(lower.length(), i + 4)));
                } else if (c2 == c1 - 1 && c3 == c2 - 1) {
                    sequences.add(lower.substring(i, Math.min(lower.length(), i + 4)));
                }
            } else if (Character.isDigit(c1) && Character.isDigit(c2) && Character.isDigit(c3)) {
                if (c2 == c1 + 1 && c3 == c2 + 1) {
                    sequences.add(lower.substring(i, Math.min(lower.length(), i + 4)));
                } else if (c2 == c1 - 1 && c3 == c2 - 1) {
                    sequences.add(lower.substring(i, Math.min(lower.length(), i + 4)));
                }
            }
        }

        // Check standard keyboard row sequences (e.g. "qwer", "asdf", "zxcv") of length >= 3
        for (String row : KEYBOARD_ROWS) {
            for (int len = 4; len >= 3; len--) {
                for (int start = 0; start <= row.length() - len; start++) {
                    String sub = row.substring(start, start + len);
                    if (lower.contains(sub) && !sequences.contains(sub)) {
                        sequences.add(sub);
                    }
                }
            }
        }

        return sequences;
    }

    private String normalizeLeetspeak(String password) {
        if (password == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : password.toCharArray()) {
            switch (c) {
                case '@':
                case '4':
                    sb.append('a');
                    break;
                case '0':
                    sb.append('o');
                    break;
                case '1':
                case '!':
                    sb.append('i');
                    break;
                case '3':
                    sb.append('e');
                    break;
                case '$':
                case '5':
                    sb.append('s');
                    break;
                case '7':
                case '+':
                    sb.append('t');
                    break;
                case '8':
                    sb.append('b');
                    break;
                default:
                    sb.append(Character.toLowerCase(c));
                    break;
            }
        }
        return sb.toString();
    }

    private void detectCommonPatternsAndSubstitutions(String password,
                                                     String normalizedLeetspeak,
                                                     List<String> matchedCommonPatterns,
                                                     List<String> detectedSubstitutions) {
        String lowerRaw = password.toLowerCase();

        for (String common : COMMON_PASSWORDS) {
            // Check direct match or substring in raw password
            if (lowerRaw.equals(common) || (common.length() >= 4 && lowerRaw.contains(common))) {
                if (!matchedCommonPatterns.contains(common)) {
                    matchedCommonPatterns.add(common);
                }
            }

            // Check if normalized leetspeak reveals a common pattern
            if (normalizedLeetspeak.contains(common) && !lowerRaw.contains(common)) {
                if (!matchedCommonPatterns.contains(common)) {
                    matchedCommonPatterns.add(common + " (via leetspeak)");
                }
                detectedSubstitutions.add("'" + common + "' masked via character substitution");
            }
        }
    }

    private List<String> extractPersonalInfoMatches(String password, UserSecurityContext userContext) {
        List<String> matches = new ArrayList<>();
        if (userContext == null || !userContext.hasUserContext()) {
            return matches;
        }

        String lower = password.toLowerCase();

        // Check username match (minimum 3 characters to avoid false alarms on short initials)
        String username = userContext.getUsername();
        if (username != null && username.length() >= 3 && lower.contains(username.toLowerCase())) {
            matches.add("Password incorporates your username ('" + username + "').");
        }

        // Check email prefix match
        String emailPrefix = userContext.getEmailPrefix();
        if (emailPrefix != null && emailPrefix.length() >= 3 && lower.contains(emailPrefix.toLowerCase())) {
            matches.add("Password incorporates your email username ('" + emailPrefix + "').");
        }

        return matches;
    }
}
