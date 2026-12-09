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
 * Identifies predictable character substitutions (e.g., '@' for 'a', '0' for 'o', '1' for 'i')
 * that attackers trivially reverse with standard dictionary mutation rules (e.g., Hashcat/John).
 */
@Component
public class PredictableSubstitutionRule implements PasswordSecurityRule {

    @Override
    public List<PasswordSignal> evaluate(String password, PasswordFeatures features, UserSecurityContext userContext) {
        List<PasswordSignal> signals = new ArrayList<>();

        if (!features.getDetectedSubstitutions().isEmpty()) {
            signals.add(new PasswordSignal(
                    PasswordCategory.PREDICTABILITY,
                    PasswordSeverity.HIGH,
                    -20,
                    "Password relies on predictable character substitutions (" + String.join(", ", features.getDetectedSubstitutions()) + "), which are systematically reversed by automated cracking rules."
            ));
        }

        return signals;
    }
}
