package com.careerforge.profile;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileModel.Employment;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExperienceCalculatorTest {
    static final YearMonth NOW = YearMonth.of(2026, 12);

    static Employment job(String start, String end, boolean current, String type, List<String> skills) {
        return new Employment(null, "Co", "Eng", null, type, PartialDate.parse(start), PartialDate.parse(end), current,
                null, List.of(), skills, null, null);
    }

    static Content of(Employment... jobs) {
        return new Content(null, null, null, null, null, null, null, List.of(jobs), null, null, null, null, null);
    }

    @Test
    void singleYearIsTwelveMonthsInclusive() {
        assertThat(ExperienceCalculator.compute(of(job("2020-01", "2020-12", false, null, List.of())), NOW).totalMonths()).isEqualTo(12);
    }

    @Test
    void sameMonthStartAndEndIsOneMonth() {
        assertThat(ExperienceCalculator.compute(of(job("2020-05", "2020-05", false, null, List.of())), NOW).totalMonths()).isEqualTo(1);
    }

    @Test
    void currentRoleRunsToNow() {
        assertThat(ExperienceCalculator.compute(of(job("2025-01", null, true, null, List.of())), NOW).totalMonths()).isEqualTo(24);
    }

    @Test
    void overlappingRolesAreNotDoubleCounted() {
        var s = ExperienceCalculator.compute(of(
                job("2018-01", "2020-06", false, null, List.of()),
                job("2020-01", "2021-12", false, null, List.of())), NOW);
        assertThat(s.totalMonths()).isEqualTo(48); // Jan 2018 .. Dec 2021
    }

    @Test
    void boundaryMonthSharedByTwoRolesCountsOnce() {
        var s = ExperienceCalculator.compute(of(
                job("2019-01", "2019-03", false, null, List.of()),
                job("2019-03", "2019-06", false, null, List.of())), NOW);
        assertThat(s.totalMonths()).isEqualTo(6);
    }

    @Test
    void gapsAreExcluded() {
        var s = ExperienceCalculator.compute(of(
                job("2015-01", "2015-12", false, null, List.of()),
                job("2017-01", "2017-12", false, null, List.of())), NOW);
        assertThat(s.totalMonths()).isEqualTo(24);
    }

    @Test
    void yearOnlyDatesAreConservativeAndFlagged() {
        var s = ExperienceCalculator.compute(of(job("2019", "2021", false, null, List.of())), NOW);
        assertThat(s.totalMonths()).isEqualTo(14); // Dec 2019 .. Jan 2021
        assertThat(s.approximate()).isTrue();
    }

    @Test
    void internshipsAreReportedSeparately() {
        var s = ExperienceCalculator.compute(of(
                job("2016-06", "2016-08", false, "internship", List.of("java")),
                job("2017-01", "2017-12", false, "full_time", List.of("java"))), NOW);
        assertThat(s.totalMonths()).isEqualTo(12);
        assertThat(s.internshipMonths()).isEqualTo(3);
        assertThat(s.bySkill().get("java").months()).isEqualTo(12);
    }

    @Test
    void perSkillExperienceUsesUnionOfRoles() {
        var s = ExperienceCalculator.compute(of(
                job("2018-01", "2019-12", false, null, List.of("java", "kafka")),
                job("2019-07", "2020-12", false, null, List.of("java"))), NOW);
        assertThat(s.bySkill().get("java").months()).isEqualTo(36);
        assertThat(s.bySkill().get("kafka").months()).isEqualTo(24);
        assertThat(s.bySkill().get("java").firstUsed()).isEqualTo(YearMonth.of(2018, 1));
        assertThat(s.bySkill().get("java").lastUsed()).isEqualTo(YearMonth.of(2020, 12));
    }

    @Test
    void futureStartIsIgnoredAndFutureEndIsCapped() {
        var s = ExperienceCalculator.compute(of(
                job("2027-03", null, true, null, List.of()),
                job("2026-11", "2027-05", false, null, List.of())), NOW);
        assertThat(s.totalMonths()).isEqualTo(2);
    }

    @Test
    void endBeforeStartCountsStartMonthOnly() {
        var s = ExperienceCalculator.compute(of(job("2020", "2020", false, null, List.of())), NOW);
        assertThat(s.totalMonths()).isEqualTo(1);
    }
}
