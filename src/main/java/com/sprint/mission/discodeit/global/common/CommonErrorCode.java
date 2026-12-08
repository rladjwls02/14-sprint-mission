package com.sprint.mission.discodeit.global.common;

import java.net.HttpURLConnection;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.event.Level;

@Getter
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public enum CommonErrorCode implements ErrorCode {
  INCORRECT_REQUEST(
      Level.WARN,
      HttpURLConnection.HTTP_BAD_REQUEST,
      "올바른 입력이 아닙니다."
  );

  Level level;
  int status;
  String message;
}
