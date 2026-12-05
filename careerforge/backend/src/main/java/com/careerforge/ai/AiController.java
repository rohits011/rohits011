package com.careerforge.ai;

import com.careerforge.ai.AiProviderService.ProviderRequest;
import com.careerforge.ai.AiProviderService.ProviderView;
import com.careerforge.ai.AiProviderService.TestResult;
import com.careerforge.shared.security.CurrentUser;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
class AiController {
    private final AiProviderService providers;
    private final AiTaskRunner runner;
    private final AiUsage usage;
    private final AiProperties props;

    AiController(AiProviderService providers, AiTaskRunner runner, AiUsage usage, AiProperties props) {
        this.providers = providers;
        this.runner = runner;
        this.usage = usage;
        this.props = props;
    }

    record Status(boolean providerConfigured, boolean consentGiven, String consentVersion, boolean usable,
                  long platformTokensUsedToday, int platformDailyQuota, List<String> platformProviders) {}

    @GetMapping("/status")
    Status status(CurrentUser user) {
        var a = runner.availability(user.id());
        return new Status(a.providerConfigured(), a.consentGiven(), a.consentVersion(), a.usable(),
                usage.tokensToday(user.id(), "platform", null), props.defaultDailyTokenQuota(),
                props.platformProviders().stream().filter(AiProperties.PlatformProvider::enabled)
                        .map(AiProperties.PlatformProvider::name).toList());
    }

    @GetMapping("/usage")
    List<Map<String, Object>> usage(CurrentUser user, @RequestParam(defaultValue = "30") int days) {
        return usage.summary(user.id(), Math.max(1, Math.min(days, 90)));
    }

    @GetMapping("/providers")
    List<ProviderView> list(CurrentUser user) {
        return providers.list(user.id());
    }

    @PostMapping("/providers")
    ResponseEntity<ProviderView> create(CurrentUser user, @Valid @RequestBody ProviderRequest req) {
        ProviderView v = providers.create(user.id(), req);
        return ResponseEntity.created(URI.create("/api/v1/ai/providers/" + v.id())).body(v);
    }

    @PutMapping("/providers/{id}")
    ProviderView update(CurrentUser user, @PathVariable UUID id, @Valid @RequestBody ProviderRequest req) {
        return providers.update(user.id(), id, req);
    }

    @DeleteMapping("/providers/{id}")
    ResponseEntity<Void> delete(CurrentUser user, @PathVariable UUID id) {
        providers.delete(user.id(), id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/providers/{id}/key")
    ResponseEntity<Void> removeKey(CurrentUser user, @PathVariable UUID id) {
        providers.removeKey(user.id(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/providers/{id}/test")
    TestResult test(CurrentUser user, @PathVariable UUID id) {
        return providers.test(user.id(), id);
    }
}
