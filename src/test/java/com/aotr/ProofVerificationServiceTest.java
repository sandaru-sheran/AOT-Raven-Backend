package com.aotr;

import com.aotr.dto.request.ProofRequest;
import com.aotr.entity.Path;
import com.aotr.entity.PathCode;
import com.aotr.entity.Section;
import com.aotr.entity.Subject;
import com.aotr.entity.UserAccount;
import com.aotr.exception.BusinessRuleException;
import com.aotr.repository.SectionRepository;
import com.aotr.repository.VerificationRecordRepository;
import com.aotr.security.SafeUrlPolicy;
import com.aotr.service.ProofVerificationService;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ProofVerificationServiceTest {
    @Test
    void rejectsIncompleteEvidenceWithoutCreatingVerification() {
        SectionRepository sections = mock(SectionRepository.class);
        VerificationRecordRepository records = mock(VerificationRecordRepository.class);
        UUID owner = UUID.randomUUID();
        Section section = new Section(new Subject(new UserAccount("a@b.test", "hash"),
                new Path(PathCode.AI, "AI"), "APIs"), 1, "api", "API");
        when(sections.findByIdAndSubjectOwnerId(any(), eq(owner))).thenReturn(Optional.of(section));

        ProofVerificationService service = new ProofVerificationService(
                sections, records, new SafeUrlPolicy());
        assertThatThrownBy(() -> service.checkProof(owner, UUID.randomUUID(),
                new ProofRequest(3, true, true, "https://example.com/proof")))
                .isInstanceOf(BusinessRuleException.class);
        verify(records, never()).save(any());
    }
}
