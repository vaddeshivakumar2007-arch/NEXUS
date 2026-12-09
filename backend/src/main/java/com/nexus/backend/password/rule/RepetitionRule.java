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
 * Detects excessive character repetition and low distinct character variety.
 */
@Component
public class RepetitionRule implements PasswordSecurityRule {

    @Override
    public List<PasswordSignal> evaluate(String password, PasswordFeatures features, UserSecurityContext userContext) {
        List<PasswordSignal> signals = new ArrayList<>();

        // Check for 3 or more consecutive identical characters
        if (!features.getRepeatedSequences().isEmpty()) {
            signals.add(new PasswordSignal(
                    PasswordCategory.REPETITION,
                    PasswordSeverity.HIGH,
                    -15,
                    "Password contains consecutive repeated characters (e.g., repeating '" + features.getRepeatedSequences().get(0) + "'), reducing entropy."
            ));
        }

        // Check for low unique character count relative to total length
        if (features.getLength() >= 6 && features.getUniqueCharCount() <= 3) {
            signals.add(new PasswordSignal(
                    PasswordCategory.REPETITION,
                    PasswordSeverity.HIGH,
                    -15,
                    "Password has very low distinct character variety (only " + features.getUniqueCharCount() + " unique characters), making it susceptible to pattern analysis."
            ));
        }

        return signals;
    }
}
