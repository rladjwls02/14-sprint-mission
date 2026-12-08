package com.sprint.mission.discodeit.auth.domain.exception;

import com.sprint.mission.discodeit.global.common.ErrorCode;
import com.sprint.mission.discodeit.global.common.exception.DiscodeitException;
import java.util.Map;

public class AuthException extends DiscodeitException {

  public AuthException(ErrorCode errorCode, Map<String, Object> details) {
    super(errorCode, details);
  }
}
