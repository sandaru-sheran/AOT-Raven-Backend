package com.aotr;

import com.aotr.dto.request.CertificateSubmissionRequest;
import com.aotr.entity.CertificateRecord;
import com.aotr.entity.UserAccount;
import com.aotr.exception.BusinessRuleException;
import com.aotr.repository.CertificateRecordRepository;
import com.aotr.repository.PortfolioSyncOutboxRepository;
import com.aotr.repository.UserAccountRepository;
import com.aotr.security.SafeUrlPolicy;
import com.aotr.service.impl.CertificateServiceImpl;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CertificateServiceTest {
    @Test
    void storesFreeEvidenceAsPendingAndDoesNotPublishIt() {
        CertificateRecordRepository certificates = mock(CertificateRecordRepository.class);
        PortfolioSyncOutboxRepository outbox = mock(PortfolioSyncOutboxRepository.class);
        UserAccountRepository users = mock(UserAccountRepository.class);
        SafeUrlPolicy urls = mock(SafeUrlPolicy.class);
        UUID owner = UUID.randomUUID();
        UserAccount user = new UserAccount("owner@example.test", "hash");
        when(users.findById(owner)).thenReturn(Optional.of(user));
        when(certificates.save(any(CertificateRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = new CertificateServiceImpl(certificates, outbox, users, urls).submit(owner,
                request(0, false));

        assertThat(result.state()).isEqualTo(com.aotr.entity.CertificateState.PENDING);
        verify(outbox, never()).save(any());
        verify(urls).requirePublicHttpUrl("https://example.com/certificate");
    }

    @Test
    void rejectsPaywalledEvidenceBeforePersistence() {
        CertificateRecordRepository certificates = mock(CertificateRecordRepository.class);
        CertificateServiceImpl service = new CertificateServiceImpl(certificates,
                mock(PortfolioSyncOutboxRepository.class), mock(UserAccountRepository.class),
                mock(SafeUrlPolicy.class));

        assertThatThrownBy(() -> service.submit(UUID.randomUUID(), request(100, false)))
                .isInstanceOf(BusinessRuleException.class);
        verify(certificates, never()).save(any());
    }

    private static CertificateSubmissionRequest request(int costCents, boolean paywall) {
        return new CertificateSubmissionRequest("Issuer", "Certificate", LocalDate.now(),
                "Cloud security fundamentals", "https://example.com/certificate",
                costCents, paywall);
    }
}
