package com.sprint.mission.discodeit.channel.api;

import java.util.Optional;
import java.util.UUID;

public interface ChannelQueryApi {

  boolean existsById(UUID channelId);

  void validateExists(UUID channelId);

  Optional<ChannelInfo> findInfo(UUID channelId);
}
