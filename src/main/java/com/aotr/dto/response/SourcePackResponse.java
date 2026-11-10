package com.aotr.dto.response;

import com.aotr.entity.SourcePack;
import java.util.UUID;

public record SourcePackResponse(UUID id, UUID sectionId, int revision, boolean retired,
                                 String content) {
    public static SourcePackResponse from(SourcePack pack) {
        return new SourcePackResponse(pack.getId(), pack.getSection().getId(),
                pack.getRevision(), pack.isRetired(), pack.getContent());
    }
}
