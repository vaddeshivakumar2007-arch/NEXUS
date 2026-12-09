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
 * Identifies commonly used passwords, dictionary terms, default credentials, and breach patterns.
 */
@Component
public class CommonPatternRule implements PasswordSecurityRule {

    @Override
    public List<PasswordSignal> evaluate(String password, PasswordFeatures features, UserSecurityContext userContext) {
        List<PasswordSignal> signals = new ArrayList<>();

        if (!features.getMatchedCommonPatterns().isEmpty()) {
            String matched = features.getMatchedCommonPatterns().get(0);
            signals.add(new PasswordSignal(
                    PasswordCategory.COMMON_PATTERN,
                    PasswordSeverity.CRITICAL,
                    -35,
                    "Password incorporates the commonly compromised dictionary pattern or default credential '" + matched + "'."
            ));
        }

        return signals;
    }
}
