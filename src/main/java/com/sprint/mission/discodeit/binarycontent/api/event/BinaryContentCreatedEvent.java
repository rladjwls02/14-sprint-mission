package com.sprint.mission.discodeit.binarycontent.api.event;

import java.util.UUID;

public record BinaryContentCreatedEvent(
    UUID binaryContentId,
    byte[] bytes
) {
}
