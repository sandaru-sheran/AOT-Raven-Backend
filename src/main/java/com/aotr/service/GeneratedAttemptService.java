package com.aotr.service;

import com.aotr.client.ai.*;
import com.aotr.dto.request.*;
import com.aotr.dto.response.GeneratedAttemptResponse;
import com.aotr.entity.*;
import com.aotr.exception.*;
import com.aotr.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.util.List;

@Service
public class GeneratedAttemptService {
    private final SectionRepository sections;
    private final SourcePackRepository packs;
    private final GeneratedAttemptRepository attempts;
    private final AiClient ai;
    private final PromptAssemblyService prompts;
    private final LocalLabSafetyValidator safety;
    private final QuizResultParser quizParser = new QuizResultParser();
    private final BossFightResultParser bossParser = new BossFightResultParser();

    public GeneratedAttemptService(SectionRepository sections, SourcePackRepository packs,
                                   GeneratedAttemptRepository attempts, AiClient ai,
                                   PromptAssemblyService prompts, LocalLabSafetyValidator safety) {
        this.sections = sections; this.packs = packs; this.attempts = attempts; this.ai = ai;
        this.prompts = prompts; this.safety = safety;
    }

    @Transactional
    public GeneratedAttemptResponse generate(UUID ownerId, UUID sectionId, GeneratedAttemptType type,
                                             AttemptGenerationRequest request) {
        Section section = sections.findByIdAndSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        if (section.isCleared()) throw new BusinessRuleException("Section is already cleared");
        if (attempts.existsBySectionIdAndTypeAndState(sectionId, type, GeneratedAttemptState.ACTIVE))
            throw new BusinessRuleException("An active attempt already exists");
        SourcePack pack = packs.findFirstBySectionIdAndRetiredFalseOrderByRevisionDesc(sectionId)
                .orElseThrow(() -> new BusinessRuleException("An approved Section Pack is required"));
        String output = ai.complete(new AiRequest(prompts.assemble(section, pack, type,
                request == null ? null : request.approvedContext()), AiTier.STANDARD, 2048)).output();
        safety.requireLocalOnly(output);
        return GeneratedAttemptResponse.from(attempts.save(new GeneratedAttempt(section, type, output)));
    }

    @Transactional
    public GeneratedAttemptResponse submit(UUID ownerId, UUID attemptId, AttemptSubmissionRequest request) {
        GeneratedAttempt attempt = attempts.findByIdAndSectionSubjectOwnerId(attemptId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));
        if (attempt.getSection().isCleared() || attempt.getState() != GeneratedAttemptState.ACTIVE)
            throw new BusinessRuleException("Attempt is no longer active");
        String line = request.resultLine();
        boolean passed;
        if (attempt.getType() == GeneratedAttemptType.QUIZ) {
            int score = quizParser.parse(line);
            passed = score >= 4;
        } else {
            passed = bossParser.parse(line);
        }
        String evidence = attempt.getType().name() + "|" + line + "|item=" + attempt.getCurrentItem();
        if (passed) {
            attempt.clear(line, evidence);
        } else {
            attempt.recordFailure(line, evidence);
        }
        return GeneratedAttemptResponse.from(attempt);
    }

    @Transactional(readOnly = true)
    public List<GeneratedAttemptResponse> list(UUID ownerId, UUID sectionId) {
        sections.findByIdAndSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        return attempts.findAllBySectionIdAndSectionSubjectOwnerIdOrderByCreatedAtDesc(sectionId, ownerId)
                .stream().map(GeneratedAttemptResponse::from).toList();
    }
}
