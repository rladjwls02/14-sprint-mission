package com.sprint.mission.discodeit.channel.domain.exception;

import com.sprint.mission.discodeit.channel.domain.ChannelErrorCode;
import java.util.Map;
import java.util.UUID;

public class ReadStatusNotFoundException extends ReadStatusException {

  public ReadStatusNotFoundException(UUID readStatusId) {
    super(ChannelErrorCode.READ_STATUS_NOT_FOUND, Map.of("readStatusId", readStatusId));
  }
}
