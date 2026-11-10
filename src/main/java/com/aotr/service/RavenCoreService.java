package com.aotr.service;

import com.aotr.client.ai.*;
import com.aotr.dto.request.SemiFinalPhaseEvidenceRequest;
import com.aotr.dto.response.RavenCoreResponse;
import com.aotr.entity.*;
import com.aotr.exception.*;
import com.aotr.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

@Service
public class RavenCoreService {
    private static final int EVIDENCE_LIMIT = 4000;
    private static final int PROMPT_LIMIT = 100_000;
    private final SubjectRepository subjects;
    private final SectionRepository sections;
    private final SemiFinalBossRepository semiFinals;
    private final VerificationRecordRepository verifications;
    private final CareerSkillRepository skills;
    private final SourcePackRepository packs;
    private final SourceEntryRepository entries;
    private final RavenCoreOperationRepository operations;
    private final RavenCorePhaseEvidenceRepository evidence;
    private final RavenCorePackProvenanceRepository provenance;
    private final AiClient ai;
    private final RavenCoreResultParser parser = new RavenCoreResultParser();

    public RavenCoreService(SubjectRepository subjects, SectionRepository sections, SemiFinalBossRepository semiFinals,
            VerificationRecordRepository verifications, CareerSkillRepository skills, SourcePackRepository packs,
            SourceEntryRepository entries, RavenCoreOperationRepository operations,
            RavenCorePhaseEvidenceRepository evidence, RavenCorePackProvenanceRepository provenance, AiClient ai) {
        this.subjects=subjects; this.sections=sections; this.semiFinals=semiFinals; this.verifications=verifications;
        this.skills=skills; this.packs=packs; this.entries=entries; this.operations=operations;
        this.evidence=evidence; this.provenance=provenance; this.ai=ai;
    }

    @Transactional
    public RavenCoreResponse start(UUID ownerId) {
        Optional<RavenCoreOperation> existing=operations.findByOwnerId(ownerId);
        if(existing.isPresent()) return response(existing.get());
        List<Subject> owned=subjects.findAllByOwnerIdOrderByName(ownerId);
        Map<PathCode, Subject> eligible=new EnumMap<>(PathCode.class);
        for(Subject subject: owned) {
            if(semiFinals.findBySubjectId(subject.getId()).map(b->b.getStatus()==SemiFinalStatus.CLEARED).orElse(false)
                    && verifiedEvidence(ownerId, subject)) eligible.putIfAbsent(subject.getPath().getCode(), subject);
        }
        if(eligible.size()!=PathCode.values().length)
            throw new BusinessRuleException("Raven Core requires one verified cleared Semi-Final in every Path");
        RavenCoreOperation op=operations.save(new RavenCoreOperation(owned.get(0).getOwner()));
        for(Subject subject: eligible.values()) {
            for(Section section: sections.findAllBySubjectIdOrderBySectionOrder(subject.getId())) {
                for(SourcePack pack:packs.findAllBySectionIdOrderByRevisionDesc(section.getId())) {
                    if(pack.isRetired()) continue;
                    String ids=entries.findAllBySourcePackId(pack.getId()).stream().map(SourceEntry::getSourceId)
                            .sorted().reduce((a,b)->a+","+b).orElse("");
                    provenance.save(new RavenCorePackProvenance(op,pack,ids));
                }
            }
        }
        return response(op);
    }

    @Transactional
    public RavenCoreResponse addPhaseEvidence(UUID ownerId, SemiFinalPhaseEvidenceRequest request) {
        RavenCoreOperation op=ownedOperation(ownerId);
        if(request==null || request.phase()==null || request.evidence()==null)
            throw new BusinessRuleException("Phase and bounded evidence are required");
        if(op.getStatus()==RavenCoreStatus.CLEARED) return response(op);
        String value=request.evidence().trim();
        if(value.isBlank() || value.length()>EVIDENCE_LIMIT) throw new BusinessRuleException("Phase evidence is required and bounded");
        RavenCorePhaseEvidence item=evidence.findByOperationIdAndPhase(op.getId(),request.phase())
                .map(old->{old.replaceEvidence(value);return old;})
                .orElseGet(()->new RavenCorePhaseEvidence(op,request.phase(),value));
        evidence.save(item); return response(op);
    }

    @Transactional
    public RavenCoreResponse evaluate(UUID ownerId) {
        RavenCoreOperation op=ownedOperation(ownerId);
        if(op.getStatus()==RavenCoreStatus.CLEARED) return response(op);
        List<RavenCorePhaseEvidence> items=evidence.findAllByOperationId(op.getId());
        EnumMap<SemiFinalPhase,String> byPhase=new EnumMap<>(SemiFinalPhase.class);
        items.forEach(item->byPhase.put(item.getPhase(),item.getEvidence()));
        for(SemiFinalPhase phase:SemiFinalPhase.values())
            if(!byPhase.containsKey(phase) || byPhase.get(phase).isBlank())
                throw new BusinessRuleException("Evidence is required for every Raven Core phase");
        String prompt=prompt(op,byPhase);
        RavenCoreResultParser.Result result=parser.parse(ai.complete(new AiRequest(prompt,AiTier.HEAVY,256)).output());
        Instant now=Instant.now();
        if(result.passed() && result.score()>=70) op.clear(result.score(),result.line(),now);
        else {
            SemiFinalPhase target=byPhase.entrySet().stream().min(Comparator.comparingInt(e->e.getValue().length()))
                    .map(Map.Entry::getKey).orElse(SemiFinalPhase.DEFEND);
            op.fail(result.score(),result.line(),target,"Penalty Lab: remediate the "+target.name()+" phase and resubmit.",now);
        }
        return response(op);
    }

    @Transactional(readOnly=true) public RavenCoreResponse get(UUID ownerId) { return response(ownedOperation(ownerId)); }

    private RavenCoreOperation ownedOperation(UUID ownerId) {
        return operations.findByOwnerId(ownerId).orElseThrow(()->new ResourceNotFoundException("Raven Core not found"));
    }
    private boolean verifiedEvidence(UUID ownerId, Subject subject) {
        List<Section> list=sections.findAllBySubjectIdOrderBySectionOrder(subject.getId());
        if(list.isEmpty()) return false;
        for(Section s:list) {
            VerificationRecord v=verifications.findBySectionId(s.getId()).orElse(null);
            CareerSkill skill=skills.findByUserIdAndSectionId(ownerId,s.getId()).orElse(null);
            if(!s.isCleared() || v==null || v.getState()!=VerificationState.VERIFIED_AND_SYNCED || skill==null || !skill.isVerified()) return false;
        }
        return true;
    }
    private String prompt(RavenCoreOperation op, Map<SemiFinalPhase,String> phases) {
        StringBuilder p=new StringBuilder("AOTR RAVEN CORE OPERATION. Evaluate only supplied evidence and source packs.\n");
        p.append("Required phases: DESIGN, BUILD, BREAK, HARDEN, REPORT, DEFEND.\n");
        phases.forEach((phase,value)->p.append(phase.name()).append(" evidence:\n").append(value).append("\n"));
        for(RavenCorePackProvenance pack:provenance.findAllByOperationId(op.getId()))
            p.append("PACK id=").append(pack.getSourcePackId()).append(" section=").append(pack.getSectionId())
             .append(" subject=").append(pack.getSubjectId()).append(" path=").append(pack.getPathCode())
             .append(" revision=").append(pack.getRevision()).append(" source_ids=").append(pack.getSourceIds())
             .append("\nCONTENT:\n").append(pack.getPackContent()).append("\n");
        if(p.length()>PROMPT_LIMIT) throw new BusinessRuleException("Raven Core request exceeds bounded input");
        return p.append("Return exactly one line: RAVEN_CORE_RESULT: score=NN/100 | PASS or FAIL").toString();
    }
    private RavenCoreResponse response(RavenCoreOperation op) {
        return RavenCoreResponse.from(op,evidence.findAllByOperationId(op.getId()),provenance.findAllByOperationId(op.getId()));
    }
}
