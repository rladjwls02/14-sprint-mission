package com.sprint.mission.discodeit.message.api;

import java.time.Instant;
import java.util.UUID;

public interface MessageQueryApi {

  Instant findLastMessageAt(UUID channelId);
}
