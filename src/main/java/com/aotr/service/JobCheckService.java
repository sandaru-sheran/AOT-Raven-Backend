package com.aotr.service;

import com.aotr.dto.request.JobCheckRequest;
import com.aotr.dto.response.JobCheckResponse;
import java.util.UUID;

public interface JobCheckService {
    JobCheckResponse check(UUID ownerId, JobCheckRequest request);
    java.util.Optional<JobCheckResponse> latest(UUID ownerId);
}
