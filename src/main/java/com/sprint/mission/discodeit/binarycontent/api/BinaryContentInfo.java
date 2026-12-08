package com.sprint.mission.discodeit.binarycontent.api;

import java.time.Instant;
import java.util.UUID;

public record BinaryContentInfo(
    UUID id,
    Instant createdAt,
    String fileName,
    Long size,
    String contentType
) {
}
