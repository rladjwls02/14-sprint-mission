package com.sprint.mission.discodeit.binarycontent.api;

import com.sprint.mission.discodeit.binarycontent.domain.BinaryContentStatus;
import java.time.Instant;
import java.util.UUID;

public record BinaryContentInfo(
    UUID id,
    Instant createdAt,
    String fileName,
    Long size,
    String contentType,
    BinaryContentStatus status
) {
}
