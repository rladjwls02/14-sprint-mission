package com.sprint.mission.discodeit.message.api;

import java.util.UUID;

public interface MessageCommandApi {

  void deleteAllByChannelId(UUID channelId);
}
