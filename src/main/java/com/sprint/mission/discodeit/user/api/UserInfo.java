package com.sprint.mission.discodeit.user.api;

import com.sprint.mission.discodeit.binarycontent.api.BinaryContentInfo;
import com.sprint.mission.discodeit.user.domain.Role;
import java.time.Instant;
import java.util.UUID;

public record UserInfo(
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
