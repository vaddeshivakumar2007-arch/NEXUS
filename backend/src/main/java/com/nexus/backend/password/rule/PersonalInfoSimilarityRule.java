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
 * Checks for personal information reuse such as the user's username or email address.
 * Never logs or stores either the password or user correlation data.
 */
@Component
public class PersonalInfoSimilarityRule implements PasswordSecurityRule {

    @Override
    public List<PasswordSignal> evaluate(String password, PasswordFeatures features, UserSecurityContext userContext) {
        List<PasswordSignal> signals = new ArrayList<>();

        if (userContext == null || !userContext.hasUserContext()) {
            return signals;
        }

        if (!features.getPersonalInfoMatches().isEmpty()) {
            for (String matchDetail : features.getPersonalInfoMatches()) {
                signals.add(new PasswordSignal(
                        PasswordCategory.PERSONAL_INFORMATION,
                        PasswordSeverity.CRITICAL,
                        -30,
                        matchDetail
                ));
            }
        }

        return signals;
    }
}
