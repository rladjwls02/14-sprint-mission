package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.user.domain.UserErrorCode;
import java.util.Map;
import java.util.UUID;

public class UserNotFoundException extends UserException {

  public UserNotFoundException(UUID userId) {
    super(UserErrorCode.USER_NOT_FOUND, Map.of("userId", userId));
  }
}
