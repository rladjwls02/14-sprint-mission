package com.sprint.mission.discodeit.user.domain.exception;

import com.sprint.mission.discodeit.global.common.ErrorCode;
import com.sprint.mission.discodeit.global.common.exception.DiscodeitException;
import java.util.Map;

public class UserException extends DiscodeitException {

  /* 왜이렇게 보일러 플레이트를 만드는지 질문하기 */
  public UserException(ErrorCode errorCode, Map<String, Object> details) {
    super(errorCode, details);
  }
}
