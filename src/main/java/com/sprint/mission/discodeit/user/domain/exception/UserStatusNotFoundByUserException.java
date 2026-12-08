package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.user.domain.UserErrorCode;
import java.util.Map;
import java.util.UUID;

public class UserStatusNotFoundByUserException extends UserStatusException {

  public UserStatusNotFoundByUserException(UUID userId) {
    super(UserErrorCode.USER_STATUS_NOT_FOUND, Map.of("userId", userId));
  }
}
