package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.user.domain.UserErrorCode;
import java.util.Map;

public class UsernameAlreadyExistsException extends UserException {

  public UsernameAlreadyExistsException(String username) {
    super(UserErrorCode.DUPLICATE_USER_NAME, Map.of("username", username));
  }
}
