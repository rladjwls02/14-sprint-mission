package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.global.common.ErrorCode;
import com.sprint.mission.discodeit.global.common.exception.DiscodeitException;
import java.util.Map;

public class UserStatusException extends DiscodeitException {

  public UserStatusException(ErrorCode errorCode, Map<String, Object> details) {
    super(errorCode, details);
  }
}
