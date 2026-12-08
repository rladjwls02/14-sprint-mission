package com.sprint.mission.discodeit.binarycontent.web.dto;

import com.sprint.mission.discodeit.binarycontent.domain.BinaryContentStatus;
import java.time.Instant;
import java.util.UUID;

public record BinaryContentDto(
    UUID id,
    Instant createdAt,
    String fileName,
    Long size,
    String contentType,
    BinaryContentStatus status
) {
}
