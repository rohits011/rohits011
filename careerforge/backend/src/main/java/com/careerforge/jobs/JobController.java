package com.careerforge.jobs;

import com.careerforge.shared.security.CurrentUser;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/jobs")
class JobController {
    private final JobService jobs;

    JobController(JobService jobs) {
        this.jobs = jobs;
    }

    @GetMapping("/{id}")
    Job get(CurrentUser user, @PathVariable UUID id) {
        return jobs.get(user.id(), id);
    }

    @DeleteMapping("/{id}")
    Job cancel(CurrentUser user, @PathVariable UUID id) {
        return jobs.cancel(user.id(), id);
    }
}
