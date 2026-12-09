package com.sprint.mission.discodeit.channel.web.dto;

import java.time.Instant;

public record ReadStatusUpdateRequest(
    Instant newLastReadAt,
    Boolean newNotificationEnabled
) {
}
