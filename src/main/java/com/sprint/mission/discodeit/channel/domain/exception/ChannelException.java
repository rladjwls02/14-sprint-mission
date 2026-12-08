package com.sprint.mission.discodeit.channel.domain.exception;

import com.sprint.mission.discodeit.global.common.ErrorCode;
import com.sprint.mission.discodeit.global.common.exception.DiscodeitException;
import java.util.Map;

public class ChannelException extends DiscodeitException {

  public ChannelException(ErrorCode errorCode, Map<String, Object> details) {
    super(errorCode, details);
  }
}
