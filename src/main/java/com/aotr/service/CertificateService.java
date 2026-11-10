package com.aotr.service;

import com.aotr.dto.request.CertificateSubmissionRequest;
import com.aotr.dto.response.CertificateResponse;
import java.util.List;
import java.util.UUID;

public interface CertificateService {
    CertificateResponse submit(UUID ownerId, CertificateSubmissionRequest request);
    CertificateResponse verify(UUID ownerId, UUID certificateId);
    CertificateResponse revoke(UUID ownerId, UUID certificateId);
    List<CertificateResponse> verified(UUID ownerId);
    List<CertificateResponse> all(UUID ownerId);
}
