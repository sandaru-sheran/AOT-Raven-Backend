package com.aotr.service.impl;

import com.aotr.dto.request.CertificateSubmissionRequest;
import com.aotr.dto.response.CertificateResponse;
import com.aotr.entity.CertificateRecord;
import com.aotr.entity.CertificateState;
import com.aotr.entity.PortfolioSyncOutbox;
import com.aotr.entity.UserAccount;
import com.aotr.exception.BusinessRuleException;
import com.aotr.exception.ResourceNotFoundException;
import com.aotr.repository.CertificateRecordRepository;
import com.aotr.repository.PortfolioSyncOutboxRepository;
import com.aotr.repository.UserAccountRepository;
import com.aotr.security.SafeUrlPolicy;
import com.aotr.service.CertificateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class CertificateServiceImpl implements CertificateService {
    private final CertificateRecordRepository certificates;
    private final PortfolioSyncOutboxRepository outbox;
    private final UserAccountRepository users;
    private final SafeUrlPolicy urls;

    public CertificateServiceImpl(CertificateRecordRepository certificates,
                                  PortfolioSyncOutboxRepository outbox,
                                  UserAccountRepository users, SafeUrlPolicy urls) {
        this.certificates = certificates;
        this.outbox = outbox;
        this.users = users;
        this.urls = urls;
    }

    @Override
    @Transactional
    public CertificateResponse submit(UUID ownerId, CertificateSubmissionRequest request) {
        validateEvidence(request);
        if (request.costCents() != 0 || request.paywall()) {
            throw new BusinessRuleException("Only free, non-paywalled certificates are accepted");
        }
        urls.requirePublicHttpUrl(request.evidenceUrl().trim());
        UserAccount user = users.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String fingerprint = fingerprint(ownerId + "|" + request.issuer().trim() + "|"
                + request.title().trim() + "|" + request.issuedOn() + "|" + request.evidenceUrl().trim());
        CertificateRecord record = new CertificateRecord(user, request.issuer().trim(),
                request.title().trim(), request.issuedOn(), request.scope().trim(),
                request.evidenceUrl().trim(), request.costCents(), request.paywall(), fingerprint);
        return CertificateResponse.from(certificates.save(record));
    }

    @Override
    @Transactional
    public CertificateResponse verify(UUID ownerId, UUID certificateId) {
        CertificateRecord record = owned(ownerId, certificateId);
        if (record.getIssuer() == null || record.getIssuer().isBlank()
                || record.getTitle() == null || record.getTitle().isBlank()
                || record.getIssuedOn() == null || record.getIssuedOn().isAfter(java.time.LocalDate.now())
                || record.getScope() == null || record.getScope().isBlank()
                || record.getEvidenceUrl() == null || record.getEvidenceUrl().isBlank()) {
            throw new BusinessRuleException("Certificate issuer, title, date, and scope are required");
        }
        if (record.getCostCents() != 0 || record.isPaywall()) {
            throw new BusinessRuleException("Only free, non-paywalled certificates can be verified");
        }
        if (record.getState() == CertificateState.REVOKED) {
            throw new BusinessRuleException("Revoked certificates cannot be verified");
        }
        record.verify();
        certificates.save(record);
        String key = "certificate:" + record.getId() + ":verified";
        if (!outbox.existsByIdempotencyKey(key)) {
            String payload = "{\"type\":\"CERTIFICATE_VERIFIED\",\"certificateId\":\""
                    + record.getId() + "\",\"issuer\":\"" + json(record.getIssuer())
                    + "\",\"title\":\"" + json(record.getTitle()) + "\"}";
            outbox.save(new PortfolioSyncOutbox(record.getUser(), key, payload, Instant.now()));
        }
        return CertificateResponse.from(record);
    }

    @Override
    @Transactional
    public CertificateResponse revoke(UUID ownerId, UUID certificateId) {
        CertificateRecord record = owned(ownerId, certificateId);
        record.revoke();
        return CertificateResponse.from(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateResponse> verified(UUID ownerId) {
        return certificates.findAllByUserIdAndState(ownerId, CertificateState.VERIFIED)
                .stream().map(CertificateResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateResponse> all(UUID ownerId) {
        return certificates.findAllByUserId(ownerId).stream().map(CertificateResponse::from).toList();
    }

    private CertificateRecord owned(UUID ownerId, UUID id) {
        return certificates.findByIdAndUserId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found"));
    }

    private void validateEvidence(CertificateSubmissionRequest request) {
        if (request.issuer() == null || request.issuer().isBlank()
                || request.title() == null || request.title().isBlank()
                || request.issuedOn() == null || request.issuedOn().isAfter(java.time.LocalDate.now())
                || request.scope() == null || request.scope().isBlank()
                || request.evidenceUrl() == null || request.evidenceUrl().isBlank()) {
            throw new BusinessRuleException("Certificate issuer, title, date, and scope are required");
        }
    }

    private static String fingerprint(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Fingerprint unavailable", exception);
        }
    }

    private static String json(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
