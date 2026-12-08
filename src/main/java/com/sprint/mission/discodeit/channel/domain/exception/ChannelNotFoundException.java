package com.sprint.mission.discodeit.channel.domain.exception;

import com.sprint.mission.discodeit.channel.domain.ChannelErrorCode;
import java.util.Map;
import java.util.UUID;

public class ChannelNotFoundException extends ChannelException {

  public ChannelNotFoundException(UUID channelId) {
    super(ChannelErrorCode.CHANNEL_NOT_FOUND, Map.of("channelId", channelId));
  }
}
