package com.aotr.dto.response;

import com.aotr.entity.ReflectionRecord;
import java.util.UUID;

public record ReflectionResponse(UUID id, UUID verificationId, String bulletOne, String bulletTwo) {
    public static ReflectionResponse from(ReflectionRecord reflection) {
        return new ReflectionResponse(reflection.getId(), reflection.getVerification().getId(),
                reflection.getBulletOne(), reflection.getBulletTwo());
    }
}
