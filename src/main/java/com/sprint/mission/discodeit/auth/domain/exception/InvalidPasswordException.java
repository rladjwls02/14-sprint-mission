package com.sprint.mission.discodeit.auth.domain.exception;

import com.sprint.mission.discodeit.auth.domain.AuthErrorCode;
import java.util.Map;

public class InvalidPasswordException extends AuthException {

  public InvalidPasswordException() {
    super(AuthErrorCode.INVALID_PASSWORD, Map.of());
  }
}
