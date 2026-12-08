package com.sprint.mission.discodeit.user.domain;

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
public enum UserErrorCode implements ErrorCode {
  USER_NOT_FOUND(
      Level.WARN,
      HttpURLConnection.HTTP_NOT_FOUND,
      "유저를 찾을 수 없습니다."
  ),
  DUPLICATE_USER_NAME(
      Level.WARN,
      HttpURLConnection.HTTP_CONFLICT,
      "이미 사용중인 이름 입니다."
  ),
  DUPLICATE_EMAIL(
      Level.WARN,
      HttpURLConnection.HTTP_CONFLICT,
      "이미 사용중인 이메일 입니다."
  ),
  USER_STATUS_NOT_FOUND(
      Level.WARN,
      HttpURLConnection.HTTP_NOT_FOUND,
      "유저 상태를 찾을 수 없습니다."
  ),
  DUPLICATE_USER_STATUS(
      Level.WARN,
      HttpURLConnection.HTTP_CONFLICT,
      "이미 유저 상태가 존재합니다."
  );

  Level level;
  int status;
  String message;
}
