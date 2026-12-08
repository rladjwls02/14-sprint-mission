package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.user.domain.UserErrorCode;
import java.util.Map;
import java.util.UUID;

public class UserStatusNotFoundException extends UserStatusException {

  public UserStatusNotFoundException(UUID userStatusId) {
    super(UserErrorCode.USER_STATUS_NOT_FOUND, Map.of("userStatusId", userStatusId));
  }
}
