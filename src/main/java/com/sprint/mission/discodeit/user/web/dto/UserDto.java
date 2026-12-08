package com.sprint.mission.discodeit.user.web.dto;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentInfo;
import com.sprint.mission.discodeit.user.domain.Role;
import java.time.Instant;
import java.util.UUID;

public record UserDto(
    UUID id,
    Instant createdAt,
    Instant updatedAt,
    String username,
    String email,
    UUID profileId,
    Boolean online,
    BinaryContentInfo profile,
    Role role
) {
}
