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
 * Evaluates password length and resistance to brute-force computational attacks.
 */
@Component
public class PasswordLengthRule implements PasswordSecurityRule {

    @Override
    public List<PasswordSignal> evaluate(String password, PasswordFeatures features, UserSecurityContext userContext) {
        List<PasswordSignal> signals = new ArrayList<>();
        int length = features.getLength();

        if (length < 8) {
            signals.add(new PasswordSignal(
                    PasswordCategory.LENGTH,
                    PasswordSeverity.CRITICAL,
                    -25,
                    "Password is very short (" + length + " characters). Minimum recommended length is 12-16 characters."
            ));
        } else if (length < 12) {
            signals.add(new PasswordSignal(
                    PasswordCategory.LENGTH,
                    PasswordSeverity.MEDIUM,
                    -10,
                    "Password length is modest (" + length + " characters). Consider expanding to at least 12-16 characters or a passphrase."
            ));
        } else if (length < 16) {
            signals.add(new PasswordSignal(
                    PasswordCategory.LENGTH,
                    PasswordSeverity.INFO,
                    10,
                    "Good password length (" + length + " characters), providing solid baseline resistance against brute-force attacks."
            ));
        } else {
            signals.add(new PasswordSignal(
                    PasswordCategory.LENGTH,
                    PasswordSeverity.INFO,
                    20,
                    "Excellent password length (" + length + " characters). Long passwords exponentially increase the search space."
            ));
        }

        return signals;
    }
}
