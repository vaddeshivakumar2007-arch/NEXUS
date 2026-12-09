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
 * Detects sequential alphabetical, numerical, and keyboard layout patterns.
 */
@Component
public class SequentialPatternRule implements PasswordSecurityRule {

    @Override
    public List<PasswordSignal> evaluate(String password, PasswordFeatures features, UserSecurityContext userContext) {
        List<PasswordSignal> signals = new ArrayList<>();

        if (!features.getSequentialPatterns().isEmpty()) {
            String primarySequence = features.getSequentialPatterns().get(0);
            signals.add(new PasswordSignal(
                    PasswordCategory.SEQUENCE,
                    PasswordSeverity.HIGH,
                    -20,
                    "Password contains a predictable sequential pattern ('" + primarySequence + "'), which is prioritized in standard password-cracking dictionaries."
            ));
        }

        return signals;
    }
}
