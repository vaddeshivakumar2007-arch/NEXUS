package com.nexus.backend.password.rule;

import com.nexus.backend.password.model.PasswordCategory;
import com.nexus.backend.password.model.PasswordFeatures;
import com.nexus.backend.password.model.PasswordSeverity;
import com.nexus.backend.password.model.PasswordSignal;
import com.nexus.backend.password.model.UserSecurityContext;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates the variety of character classes (uppercase, lowercase, numbers, special characters).
 */
@Component
public class CharacterDiversityRule implements PasswordSecurityRule {

    @Override
    public List<PasswordSignal> evaluate(String password, PasswordFeatures features, UserSecurityContext userContext) {
        List<PasswordSignal> signals = new ArrayList<>();
        int typeCount = features.getDistinctCharacterTypesCount();

        if (typeCount == 1) {
            if (features.hasDigits()) {
                signals.add(new PasswordSignal(
                        PasswordCategory.CHARACTER_DIVERSITY,
                        PasswordSeverity.HIGH,
                        -20,
                        "Password consists exclusively of numeric digits, making it trivial for automated guessing tools."
                ));
            } else if (features.hasLowercase()) {
                signals.add(new PasswordSignal(
                        PasswordCategory.CHARACTER_DIVERSITY,
                        PasswordSeverity.HIGH,
                        -15,
                        "Password contains only lowercase letters with no uppercase letters, digits, or symbols."
                ));
            } else if (features.hasUppercase()) {
                signals.add(new PasswordSignal(
                        PasswordCategory.CHARACTER_DIVERSITY,
                        PasswordSeverity.HIGH,
                        -15,
                        "Password contains only uppercase letters with no lowercase letters, digits, or symbols."
                ));
            } else {
                signals.add(new PasswordSignal(
                        PasswordCategory.CHARACTER_DIVERSITY,
                        PasswordSeverity.HIGH,
                        -15,
                        "Password contains only a single character type, severely restricting character search space."
                ));
            }
        } else if (typeCount == 2) {
            List<String> missing = new ArrayList<>();
            if (!features.hasUppercase()) missing.add("uppercase letters");
            if (!features.hasLowercase()) missing.add("lowercase letters");
            if (!features.hasDigits()) missing.add("numbers");
            if (!features.hasSpecialChars()) missing.add("special symbols");

            signals.add(new PasswordSignal(
                    PasswordCategory.CHARACTER_DIVERSITY,
                    PasswordSeverity.LOW,
                    -5,
                    "Password uses only 2 character classes. Consider adding " + String.join(" and ", missing) + "."
            ));
        } else if (typeCount == 3) {
            signals.add(new PasswordSignal(
                    PasswordCategory.CHARACTER_DIVERSITY,
                    PasswordSeverity.INFO,
                    10,
                    "Good character diversity incorporating 3 distinct character classes."
            ));
        } else if (typeCount == 4) {
            signals.add(new PasswordSignal(
                    PasswordCategory.CHARACTER_DIVERSITY,
                    PasswordSeverity.INFO,
                    15,
                    "Comprehensive character diversity combining uppercase letters, lowercase letters, numbers, and symbols."
            ));
        }

        return signals;
    }
}
