package com.sprint.mission.discodeit.message.domain;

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
public enum MessageErrorCode implements ErrorCode {
  MESSAGE_NOT_FOUND(
      Level.WARN,
      HttpURLConnection.HTTP_NOT_FOUND,
      "메세지 찾을 수 없습니다."
  );

  Level level;
  int status;
  String message;
}
