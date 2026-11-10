package com.aotr;

import com.aotr.dto.request.JobCheckRequest;
import com.aotr.entity.*;
import com.aotr.repository.*;
import com.aotr.security.SafeUrlPolicy;
import com.aotr.service.impl.JobCheckServiceImpl;
import com.aotr.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JobCheckServiceTest {
    private final UUID owner = UUID.randomUUID();
    private final UserAccount user = new UserAccount("job@example.test", "hash");

    @Test void automaticRunInsideSevenDaysIsBlockedButManualOverrideRuns() {
        var repo = mock(JobCheckRecordRepository.class);
        var now = Instant.parse("2026-01-08T00:00:00Z");
        when(repo.findTopByUserIdOrderByCheckedAtDesc(owner)).thenReturn(
                Optional.of(new JobCheckRecord(user, "old", now.minus(Duration.ofDays(1)), JobCheckStatus.COMPLETED, false)));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        var service = service(repo, Clock.fixed(now, ZoneOffset.UTC));
        assertThat(service.check(owner, new JobCheckRequest(false, List.of())).status())
                .isEqualTo("COOLDOWN_BLOCKED");
        assertThat(service.check(owner, new JobCheckRequest(true, List.of(posting("USD", "YEAR", "80000",
                "Java")))).status()).isEqualTo("COMPLETED");
    }

    @Test void absentSourceReportsBrowsingUnavailableAndLowConfidenceIsNotAccepted() {
        var repo = mock(JobCheckRecordRepository.class);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        var service = service(repo, Clock.systemUTC());
        assertThat(service.check(owner, new JobCheckRequest(true, List.of())).status())
                .isEqualTo("BROWSING_UNAVAILABLE");
        assertThat(service.check(owner, new JobCheckRequest(true, List.of(
                posting("USD", "YEAR", "80000", "Java", new BigDecimal("0.2"))))).status())
                .isEqualTo("LOW_CONFIDENCE");
    }

    @Test void explicitSalaryRequiresCurrencyAndPeriod() {
        var repo = mock(JobCheckRecordRepository.class);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        var p = new JobCheckRequest.Posting("Engineer", "Acme", "https://example.test/job",
                LocalDate.now(), BigDecimal.ONE, null, new BigDecimal("1"), null, null);
        assertThatThrownBy(() -> service(repo, Clock.systemUTC())
                .check(owner, new JobCheckRequest(true, List.of(p))))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test void onlyVerifiedSkillsAreExcludedFromMissingSkills() {
        var repo = mock(JobCheckRecordRepository.class);
        var careers = mock(CareerSkillRepository.class);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        Subject subject = mock(Subject.class);
        Section section = mock(Section.class);
        when(section.getSkillKey()).thenReturn("java");
        when(section.getSkillName()).thenReturn("Java");
        CareerSkill verified = mock(CareerSkill.class);
        when(verified.getSection()).thenReturn(section);
        when(careers.findAllByUserIdAndVerifiedTrue(owner)).thenReturn(List.of(verified));
        var result = service(repo, careers, Clock.systemUTC()).check(owner,
                new JobCheckRequest(true, List.of(posting("USD", "YEAR", null, "Java, Kubernetes"))));
        assertThat(result.status()).isEqualTo("COMPLETED");
        JobCheckRecord saved = (JobCheckRecord) mocking(repo).get(0);
        assertThat(saved.getPostings().get(0).getMissingSkills()).isEqualTo("Kubernetes");
    }

    @Test void cooldownUsesInstantNotHostTimezone() {
        var repo = mock(JobCheckRecordRepository.class);
        Instant checked = Instant.parse("2026-01-01T23:30:00Z");
        when(repo.findTopByUserIdOrderByCheckedAtDesc(owner)).thenReturn(
                Optional.of(new JobCheckRecord(user, "old", checked, JobCheckStatus.COMPLETED, false)));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        Instant now = Instant.parse("2026-01-08T23:29:59Z");
        assertThat(service(repo, Clock.fixed(now, ZoneId.of("Pacific/Kiritimati")))
                .check(owner, new JobCheckRequest(false, List.of())).status())
                .isEqualTo("COOLDOWN_BLOCKED");
    }

    private JobCheckServiceImpl service(JobCheckRecordRepository repo, Clock clock) {
        return service(repo, mock(CareerSkillRepository.class), clock);
    }
    private JobCheckServiceImpl service(JobCheckRecordRepository repo, CareerSkillRepository careers, Clock clock) {
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        return new JobCheckServiceImpl(repo, mockUsers(), careers, mock(SafeUrlPolicy.class), clock);
    }
    private UserAccountRepository mockUsers() {
        var users = mock(UserAccountRepository.class);
        when(users.findById(owner)).thenReturn(Optional.of(user));
        return users;
    }
    private static JobCheckRequest.Posting posting(String currency, String period, String salary, String skills) {
        return posting(currency, period, salary, skills, BigDecimal.ONE);
    }
    private static JobCheckRequest.Posting posting(String currency, String period, String salary, String skills,
                                                   BigDecimal confidence) {
        return new JobCheckRequest.Posting("Engineer", "Acme", "https://example.test/job",
                LocalDate.now(), confidence, currency,
                salary == null ? null : new BigDecimal(salary), period, skills);
    }
    @SuppressWarnings("unchecked")
    private static List<JobCheckRecord> mocking(JobCheckRecordRepository repo) {
        var captor = org.mockito.ArgumentCaptor.forClass(JobCheckRecord.class);
        verify(repo, atLeastOnce()).save(captor.capture());
        return captor.getAllValues();
    }
}
