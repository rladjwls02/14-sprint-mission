package com.sprint.mission.discodeit.channel.domain.exception;

import com.sprint.mission.discodeit.channel.domain.ChannelErrorCode;
import java.util.Map;
import java.util.UUID;

public class PrivateChannelUpdateException extends ChannelException {

  public PrivateChannelUpdateException(UUID channelId) {
    super(ChannelErrorCode.PRIVATE_CHANNEL_UPDATE, Map.of("channelId", channelId));
  }
}
