package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.user.domain.UserErrorCode;
import java.util.Map;

public class UserNotFoundByUsernameException extends UserException {

  public UserNotFoundByUsernameException(String username) {
    super(UserErrorCode.USER_NOT_FOUND, Map.of("username", username));
  }
}
