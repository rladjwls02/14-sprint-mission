package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.user.domain.UserErrorCode;
import java.util.Map;
import java.util.UUID;

public class UserStatusAlreadyExistsException extends UserStatusException {

  public UserStatusAlreadyExistsException(UUID userId) {
    super(UserErrorCode.DUPLICATE_USER_STATUS, Map.of("userId", userId));
  }
}
