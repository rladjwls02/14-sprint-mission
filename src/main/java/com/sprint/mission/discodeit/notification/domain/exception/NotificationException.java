package com.sprint.mission.discodeit.notification.domain.exception;

import com.sprint.mission.discodeit.global.common.ErrorCode;
import com.sprint.mission.discodeit.global.common.exception.DiscodeitException;
import java.util.Map;

public class NotificationException extends DiscodeitException {

  public NotificationException(ErrorCode errorCode, Map<String, Object> details) {
    super(errorCode, details);
  }
}
