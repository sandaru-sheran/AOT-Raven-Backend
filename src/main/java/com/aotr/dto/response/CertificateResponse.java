package com.aotr.dto.response;

import com.aotr.entity.CertificateRecord;
import com.aotr.entity.CertificateState;
import java.time.LocalDate;
import java.util.UUID;

public record CertificateResponse(UUID id, String issuer, String title, LocalDate issuedOn,
                                  String scope, String evidenceUrl, CertificateState state) {
    public static CertificateResponse from(CertificateRecord certificate) {
        return new CertificateResponse(certificate.getId(), certificate.getIssuer(),
                certificate.getTitle(), certificate.getIssuedOn(), certificate.getScope(),
                certificate.getEvidenceUrl(), certificate.getState());
    }
}
