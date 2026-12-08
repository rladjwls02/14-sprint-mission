package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.user.domain.UserErrorCode;
import java.util.Map;

public class EmailAlreadyExistsException extends UserException {

  public EmailAlreadyExistsException(String email) {
    super(UserErrorCode.DUPLICATE_EMAIL, Map.of("email", email));
  }
}
