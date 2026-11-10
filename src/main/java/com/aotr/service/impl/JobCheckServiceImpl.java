package com.aotr.service.impl;

import com.aotr.dto.request.JobCheckRequest;
import com.aotr.dto.response.JobCheckResponse;
import com.aotr.entity.*;
import com.aotr.exception.BusinessRuleException;
import com.aotr.exception.ResourceNotFoundException;
import com.aotr.repository.*;
import com.aotr.security.SafeUrlPolicy;
import com.aotr.service.JobCheckParser;
import com.aotr.service.JobCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
public class JobCheckServiceImpl implements JobCheckService {
    private static final Duration COOLDOWN = Duration.ofDays(7);
    private static final java.math.BigDecimal MIN_CONFIDENCE = new java.math.BigDecimal("0.50");
    private final JobCheckRecordRepository checks;
    private final UserAccountRepository users;
    private final CareerSkillRepository skills;
    private final SafeUrlPolicy urls;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Optional<JobCheckResponse> latest(UUID ownerId) {
        return checks.findTopByUserIdOrderByCheckedAtDesc(ownerId).map(JobCheckResponse::from);
    }

    @Autowired
    public JobCheckServiceImpl(JobCheckRecordRepository checks, UserAccountRepository users,
                               CareerSkillRepository skills, SafeUrlPolicy urls) {
        this(checks, users, skills, urls, Clock.systemUTC());
    }
    public JobCheckServiceImpl(JobCheckRecordRepository checks, UserAccountRepository users,
                               CareerSkillRepository skills, SafeUrlPolicy urls, Clock clock) {
        this.checks = checks; this.users = users; this.skills = skills; this.urls = urls; this.clock = clock;
    }

    @Override
    @Transactional
    public JobCheckResponse check(UUID ownerId, JobCheckRequest request) {
        Instant now = clock.instant();
        if (!request.manualOverride() && checks.findTopByUserIdOrderByCheckedAtDesc(ownerId)
                .filter(last -> last.getCheckedAt().plus(COOLDOWN).isAfter(now)).isPresent()) {
            JobCheckRecord blocked = new JobCheckRecord(user(ownerId), runKey(now),
                    now, JobCheckStatus.COOLDOWN_BLOCKED, false);
            return JobCheckResponse.from(checks.save(blocked));
        }
        List<JobCheckRequest.Posting> postings =
                request.postings() == null ? List.of() : request.postings();
        for (JobCheckRequest.Posting posting : postings) {
            if (posting.confidence() == null || posting.sourceDate() == null
                    || posting.sourceUrl() == null || posting.sourceUrl().isBlank()) {
                throw new BusinessRuleException("Checked source URL, date, and confidence are required");
            }
            JobCheckParser.validate(posting);
            urls.requirePublicHttpUrl(posting.sourceUrl().trim());
        }
        JobCheckStatus status = postings.isEmpty() ? JobCheckStatus.BROWSING_UNAVAILABLE
                : postings.stream().anyMatch(p -> p.confidence().compareTo(MIN_CONFIDENCE) < 0)
                ? JobCheckStatus.LOW_CONFIDENCE : JobCheckStatus.COMPLETED;
        JobCheckRecord record = new JobCheckRecord(user(ownerId), runKey(now), now,
                status, request.manualOverride());
        if (!postings.isEmpty()) {
            JobCheckRequest.Posting first = postings.get(0);
            record.setSourceMetadata(first.sourceUrl(), first.sourceDate(), first.confidence());
        }
        if (status == JobCheckStatus.COMPLETED) {
            for (JobCheckRequest.Posting posting : postings) {
                String missing = missingSkills(ownerId, posting.requiredSkills());
                record.addPosting(new JobPostingRecord(record, posting.title().trim(),
                        posting.company() == null ? null : posting.company().trim(),
                        posting.sourceUrl().trim(), posting.currency(), posting.explicitSalary(),
                        posting.salaryPeriod(), missing));
            }
        }
        return JobCheckResponse.from(checks.save(record));
    }

    private UserAccount user(UUID id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    private String missingSkills(UUID ownerId, String required) {
        if (required == null || required.isBlank()) return "";
        Set<String> verified = new HashSet<>();
        for (CareerSkill skill : skills.findAllByUserIdAndVerifiedTrue(ownerId)) {
            verified.add(JobCheckParser.normalizeSkill(skill.getSection().getSkillKey()));
            verified.add(JobCheckParser.normalizeSkill(skill.getSection().getSkillName()));
        }
        return Arrays.stream(required.split(","))
                .map(String::trim).filter(s -> !s.isBlank())
                .filter(s -> !verified.contains(JobCheckParser.normalizeSkill(s)))
                .distinct().reduce((a,b) -> a + ", " + b).orElse("");
    }
    private static String runKey(Instant instant) { return instant.toString() + ":" + UUID.randomUUID(); }
}
