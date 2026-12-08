package com.sprint.mission.discodeit.message.domain.exception;

import com.sprint.mission.discodeit.message.domain.MessageErrorCode;
import java.util.Map;
import java.util.UUID;

public class MessageNotFoundException extends MessageException {

  public MessageNotFoundException(UUID messageId) {
    super(MessageErrorCode.MESSAGE_NOT_FOUND, Map.of("messageId", messageId));
  }
}
