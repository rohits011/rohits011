package com.careerforge.identity;

import com.careerforge.shared.AccountDataContributor;
import com.careerforge.shared.config.CareerForgeProperties;
import com.careerforge.shared.security.CurrentUser;
import com.careerforge.shared.web.ApiException;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
class MeController {
    private final UserAccountService accounts;
    private final List<AccountDataContributor> contributors;
    private final CareerForgeProperties props;
    private final Clock clock;
    private final String consentVersion;

    MeController(UserAccountService accounts, List<AccountDataContributor> contributors, CareerForgeProperties props,
            Clock clock, @Value("${careerforge.ai.consent-version}") String consentVersion) {
        this.accounts = accounts;
        this.contributors = contributors;
        this.props = props;
        this.clock = clock;
        this.consentVersion = consentVersion;
    }

    @GetMapping("/health")
    Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/me")
    Map<String, Object> me(CurrentUser user) {
        var s = accounts.settings(user.id());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", user.id());
        body.put("email", user.email());
        body.put("emailVerified", user.emailVerified());
        body.put("settings", s);
        body.put("aiConsentCurrent", s.hasAiConsent(consentVersion));
        body.put("aiConsentVersion", consentVersion);
        return body;
    }

    @PatchMapping("/me/settings")
    UserAccountService.UserSettings patchSettings(CurrentUser user, @Valid @RequestBody UserAccountService.SettingsPatch patch) {
        return accounts.updateSettings(user.id(), patch, consentVersion);
    }

    @GetMapping("/me/export")
    ResponseEntity<Map<String, Object>> export(CurrentUser user) {
        requireRecentSignIn(user);
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("exportedAt", Instant.now(clock));
        doc.put("user", Map.of("id", user.id(), "email", String.valueOf(user.email())));
        doc.put("settings", accounts.settings(user.id()));
        for (AccountDataContributor c : contributors) doc.put(c.section(), c.exportFor(user.id()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"careerforge-export.json\"")
                .contentType(MediaType.APPLICATION_JSON).body(doc);
    }

    @DeleteMapping("/me")
    ResponseEntity<Void> delete(CurrentUser user) {
        requireRecentSignIn(user);
        accounts.deleteAccount(user.id(), user.firebaseUid());
        return ResponseEntity.noContent().build();
    }

    private void requireRecentSignIn(CurrentUser user) {
        if (!user.signedInWithin(props.auth().reauthMaxAge(), clock)) throw ApiException.reauthRequired();
    }
}
