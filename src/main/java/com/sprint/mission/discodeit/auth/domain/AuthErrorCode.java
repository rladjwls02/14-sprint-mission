package com.sprint.mission.discodeit.auth.domain;

import com.sprint.mission.discodeit.global.common.ErrorCode;
import java.net.HttpURLConnection;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.event.Level;

@Getter
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public enum AuthErrorCode implements ErrorCode {
  INVALID_PASSWORD(
      Level.WARN,
      HttpURLConnection.HTTP_BAD_REQUEST,
      "비밀번호가 일치하지 않습니다."
  ),
  INVALID_TOKEN(
      Level.WARN,
      HttpURLConnection.HTTP_UNAUTHORIZED,
      "유효하지 않은 토큰입니다."
  );

  Level level;
  int status;
  String message;
}
