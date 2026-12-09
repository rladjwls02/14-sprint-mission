package com.sprint.mission.discodeit.auth.api.event;

import com.sprint.mission.discodeit.user.domain.Role;
import java.util.UUID;

public record RoleUpdatedEvent(
    UUID userId,
    Role oldRole,
    Role newRole
) {
}
