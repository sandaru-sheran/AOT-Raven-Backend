package com.aotr.dto.response;

import com.aotr.entity.Path;
import java.util.UUID;

public record PathResponse(UUID id, String code, String displayName) {
    public static PathResponse from(Path path) {
        return new PathResponse(path.getId(), path.getCode().name(), path.getDisplayName());
    }
}
