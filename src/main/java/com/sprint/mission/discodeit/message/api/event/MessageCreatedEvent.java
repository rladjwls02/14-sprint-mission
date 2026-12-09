package com.sprint.mission.discodeit.message.api.event;

import java.util.UUID;

public record MessageCreatedEvent(
    UUID messageId,
    UUID channelId,
    String channelName,
    UUID authorId,
    String authorName,
    String content
) {

}
