package com.careerforge.shared;

import java.util.UUID;

/** Each module contributes its user-owned data to the account export (GDPR/DPDP data portability). */
public interface AccountDataContributor {
    /** Section name in the export document, e.g. "profiles". */
    String section();

    Object exportFor(UUID userId);
}
